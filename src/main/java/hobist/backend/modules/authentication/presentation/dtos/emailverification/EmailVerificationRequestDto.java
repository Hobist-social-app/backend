package hobist.backend.modules.authentication.presentation.dtos.emailverification;

import jakarta.validation.constraints.NotBlank;

public record EmailVerificationRequestDto(@NotBlank String token) {
}
