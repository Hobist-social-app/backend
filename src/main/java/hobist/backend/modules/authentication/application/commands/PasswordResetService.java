package hobist.backend.modules.authentication.application.commands;

import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenCreationService;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.users.application.query.UserAttributesQueryService;
import hobist.backend.shared.domain.exceptions.ResourceNotFoundException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;

@Service
@Validated
@RequiredArgsConstructor
public class PasswordResetService {

    private final OneTimeTokenCreationService oneTimeTokenCreationService;
    private final UserAttributesQueryService userAttributesQueryService;

    @Value("${onetimetoken.expiration}")
    private long tokenExpirationSeconds;

    public void requestReset(@NotBlank @Email String email) throws Exception, ResourceNotFoundException {
        Instant expiresAt = Instant.now().plusSeconds(tokenExpirationSeconds);

        if(!userAttributesQueryService.existsByEmail(email)){
            throw new ResourceNotFoundException("Email not found");
        }

        var token=oneTimeTokenCreationService.createToken(email, expiresAt, TokenType.PASSWORD_RESET);

       oneTimeTokenCreationService.publishEventForSendingTokenOverEmail(token, email, null, TokenType.PASSWORD_RESET);
    }

    public void ResetPassword(){
        throw new NotImplementedException();
    }

}
