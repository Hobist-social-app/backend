package hobist.backend.shared.infrastructure.email.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailArgumentDto(
       @NotBlank @Email String to,
       @NotBlank String subject,
       @NotBlank String emailIntroduction,
       @NotBlank String emailBody,
       String link) {
}
