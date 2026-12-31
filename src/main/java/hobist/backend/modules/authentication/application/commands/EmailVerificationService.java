package hobist.backend.modules.authentication.application.commands;

import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenConsumptionService;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.users.application.commands.UserEmailVerificationAttributeToggleTrueService;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
public class EmailVerificationService {

    private final OneTimeTokenConsumptionService tokenConsumptionService;
    private final UserEmailVerificationAttributeToggleTrueService emailVerificationCommand;

    @Transactional
    public void verifyEmail(@NotBlank String rawToken) {
        var userId = tokenConsumptionService.consume(rawToken, TokenType.EMAIL_VERIFICATION);
        emailVerificationCommand.markEmailVerified(userId);
    }
}
