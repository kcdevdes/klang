package klang.api;

import klang.ast.Ast;
import klang.error.ErrorPhase;
import klang.error.KlangError;
import klang.error.SourceSpan;
import klang.module.FileModuleLoader;
import klang.module.LoadedModule;
import klang.module.ModuleLoader;
import klang.parse.ParseOutput;
import klang.parse.ParserFacade;
import klang.parse.SourceFile;
import klang.parse.SourceLoader;
import klang.runtime.BuiltinRegistry;
import klang.runtime.Environment;
import klang.runtime.Interpreter;
import klang.runtime.KValue;
import klang.runtime.RuntimeError;
import klang.sema.ResolvedProgram;
import klang.sema.SemanticAnalyzer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class KlangEngineImpl implements KlangEngine {
    private final Path stdlibDir;
    private final ParserFacade parserFacade = new ParserFacade();
    private final SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();

    public KlangEngineImpl(Path stdlibDir) {
        this.stdlibDir = stdlibDir;
    }

    @Override
    public ExecutionResult run(Path file, EngineOptions options) {
        Session session = new Session(options == null ? EngineOptions.defaults() : options);
        session.executeMain(file.toAbsolutePath().normalize());
        return new ExecutionResult(session.errors.isEmpty(), List.copyOf(session.errors));
    }

    private final class Session {
        private final EngineOptions options;
        private final List<KlangError> errors = new ArrayList<>();
        private final ModuleLoader moduleLoader;

        private Session(EngineOptions options) {
            this.options = options;
            this.moduleLoader = new FileModuleLoader(stdlibDir, this::executeModule);
        }

        private void executeMain(Path file) {
            try {
                executeModule(file);
            } catch (AbortExecution ignored) {
            }
        }

        private LoadedModule executeModule(Path modulePath) {
            SourceFile sourceFile;
            try {
                sourceFile = SourceLoader.load(modulePath);
            } catch (IOException e) {
                errors.add(new KlangError(
                        ErrorPhase.PARSE,
                        SourceSpan.unknown(modulePath.toString()),
                        "소스 파일을 읽을 수 없습니다: " + e.getMessage()
                ));
                throw new AbortExecution();
            }

            ParseOutput parseOutput = parserFacade.parse(sourceFile);
            if (!parseOutput.errors().isEmpty()) {
                errors.addAll(parseOutput.errors());
                throw new AbortExecution();
            }

            Ast.Program program = parseOutput.program();
            SemanticAnalyzer.Result semaResult = semanticAnalyzer.analyze(program);
            if (!semaResult.errors().isEmpty()) {
                errors.addAll(semaResult.errors());
                throw new AbortExecution();
            }

            ResolvedProgram resolvedProgram = semaResult.program();
            Environment env = new Environment(null);
            BuiltinRegistry.install(env, options.out());

            Interpreter interpreter = new Interpreter(env, moduleLoader, modulePath);
            try {
                interpreter.executeProgram(resolvedProgram.program());
            } catch (RuntimeError e) {
                errors.add(new KlangError(ErrorPhase.RUNTIME, e.span(), e.getMessage()));
                throw new AbortExecution();
            }

            Map<String, KValue> exports = env.snapshotValues();
            return new LoadedModule(modulePath, exports);
        }
    }

    private static final class AbortExecution extends RuntimeException {
    }
}
