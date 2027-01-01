package hobist.backend.modules.authentication.application.commands;

import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenCreationService;
import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenConsumptionService;
import hobist.backend.modules.users.application.commands.UserPasswordChangeService;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.users.application.query.UserAttributesQueryService;
import hobist.backend.shared.domain.exceptions.ResourceNotFoundException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
public class PasswordResetService {

    private final OneTimeTokenCreationService oneTimeTokenCreationService;
    private final UserAttributesQueryService userAttributesQueryService;

    private final OneTimeTokenConsumptionService oneTimeTokenConsumptionService;
    private final UserPasswordChangeService userPasswordChangeService;

    public void requestReset(@NotBlank @Email String email) throws Exception, ResourceNotFoundException {
        if(!userAttributesQueryService.existsByEmail(email)){
            throw new ResourceNotFoundException("Email not found");
        }

        oneTimeTokenCreationService.issueTokenByEmail(email, null, TokenType.PASSWORD_RESET);
    }

    @Transactional
    public void resetPassword(@NotBlank String token, @NotBlank String newPassword) {
        var userId = oneTimeTokenConsumptionService.consume(token, TokenType.PASSWORD_RESET);
        userPasswordChangeService.changePassword(userId, newPassword);
    }

}
