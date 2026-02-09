package klang;

import klang.api.EngineOptions;
import klang.api.ExecutionResult;
import klang.api.KlangEngine;
import klang.api.KlangEngineImpl;
import klang.error.ErrorPhase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KlangEngineTest {
    @TempDir
    Path tempDir;

    @Test
    void specArithmeticExampleWorks() throws Exception {
        RunOutcome outcome = run("""
                더하기 정의(가, 나): 가 + 나 반환

                x = 10
                y = 20
                (x, y) 더하기 출력
                """, Map.of());

        assertTrue(outcome.result().success());
        assertEquals("30\n", outcome.stdout());
    }

    @Test
    void classAndMethodCallWorks() throws Exception {
        RunOutcome outcome = run("""
                자동차 설계:
                  속도 = 0

                  가속 정의(자신, 값):
                    자신.속도 = 자신.속도 + 값

                  출력 정의(자신):
                    자신.속도 반환

                차 = 자동차()
                (차, 10) 가속
                (차) 출력 출력
                """, Map.of());

        assertTrue(outcome.result().success());
        assertEquals("10\n", outcome.stdout());
    }

    @Test
    void forRangeBuiltinWorks() throws Exception {
        RunOutcome outcome = run("""
                (3) 범위 안 i 반복:
                  (i) 출력
                """, Map.of());

        assertTrue(outcome.result().success());
        assertEquals("0\n1\n2\n", outcome.stdout());
    }

    @Test
    void importAliasWorks() throws Exception {
        RunOutcome outcome = run("""
                샘플에서 값를 v으로 불러오기
                (v) 출력
                """, Map.of("샘플.kl", "값 = 7\n"));

        assertTrue(outcome.result().success());
        assertEquals("7\n", outcome.stdout());
    }

    @Test
    void returnOutsideFunctionIsSemanticError() throws Exception {
        RunOutcome outcome = run("""
                1 반환
                """, Map.of());

        assertFalse(outcome.result().success());
        assertEquals(ErrorPhase.SEMA, outcome.result().errors().get(0).phase());
    }

    @Test
    void undefinedNameIsRuntimeError() throws Exception {
        RunOutcome outcome = run("""
                (x) 출력
                """, Map.of());

        assertFalse(outcome.result().success());
        assertEquals(ErrorPhase.RUNTIME, outcome.result().errors().get(0).phase());
    }

    @Test
    void mixedIndentationIsLexError() throws Exception {
        RunOutcome outcome = run("""
                만약 참:
                  (1) 출력
                \t(2) 출력
                """, Map.of());

        assertFalse(outcome.result().success());
        assertEquals(ErrorPhase.LEX, outcome.result().errors().get(0).phase());
    }

    private RunOutcome run(String mainSource, Map<String, String> modules) throws Exception {
        Path stdlibDir = tempDir.resolve("stdlib");
        Files.createDirectories(stdlibDir);

        for (Map.Entry<String, String> entry : modules.entrySet()) {
            Files.writeString(tempDir.resolve(entry.getKey()), entry.getValue(), StandardCharsets.UTF_8);
        }

        Path mainFile = tempDir.resolve("main.kl");
        Files.writeString(mainFile, mainSource, StandardCharsets.UTF_8);

        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();

        KlangEngine engine = new KlangEngineImpl(stdlibDir);
        ExecutionResult result = engine.run(
                mainFile,
                new EngineOptions(
                        false,
                        new PrintStream(outBuffer, true, StandardCharsets.UTF_8),
                        new PrintStream(errBuffer, true, StandardCharsets.UTF_8)
                )
        );

        return new RunOutcome(
                result,
                outBuffer.toString(StandardCharsets.UTF_8),
                errBuffer.toString(StandardCharsets.UTF_8)
        );
    }

    private record RunOutcome(ExecutionResult result, String stdout, String stderr) {
    }
}
