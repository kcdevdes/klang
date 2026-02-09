package klang.api;

import klang.error.KlangError;

import java.util.List;

public record ExecutionResult(
        boolean success,
        List<KlangError> errors
) {
}
