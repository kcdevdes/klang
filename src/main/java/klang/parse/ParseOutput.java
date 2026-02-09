package klang.parse;

import klang.ast.Ast;
import klang.error.KlangError;

import java.util.List;

public record ParseOutput(Ast.Program program, List<KlangError> errors) {
}
