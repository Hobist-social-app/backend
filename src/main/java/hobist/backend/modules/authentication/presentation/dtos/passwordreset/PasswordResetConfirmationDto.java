package hobist.backend.modules.authentication.presentation.dtos.passwordreset;

import jakarta.validation.constraints.NotBlank;

public record PasswordResetConfirmationDto(@NotBlank String token, @NotBlank String newPassword) {
}
