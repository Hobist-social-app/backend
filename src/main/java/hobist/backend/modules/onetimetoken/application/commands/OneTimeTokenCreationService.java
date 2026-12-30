package hobist.backend.modules.onetimetoken.application.commands;

import hobist.backend.modules.onetimetoken.domain.OneTimeToken;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.onetimetoken.infrastructure.OneTimeTokenRepository;
import hobist.backend.modules.onetimetoken.infrastructure.TokenProvider;
import hobist.backend.modules.users.application.query.UserAttributesQueryService;
import hobist.backend.shared.domain.valueobjects.EntityId;
import hobist.backend.shared.infrastructure.email.dtos.EmailArgumentDto;
import hobist.backend.shared.infrastructure.email.events.EmailSendingRequestedEvent;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.sql.SQLException;
import java.time.Instant;

@RequiredArgsConstructor
@Service
@Validated
@Slf4j
public class OneTimeTokenCreationService {

    private final UserAttributesQueryService userAttributesQueryService;
    private final OneTimeTokenRepository oneTimeTokenRepository;
    private final TokenProvider tokenProvider;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${onetimetoken.expiration}")
    private long tokenExpirationSeconds;

    @Value("${frontend.address}")
    private String frontendAddress;

    @Value("${frontend.password-reset-link}")
    private String passwordResetLink;

    @Value("${frontend.email-verification-link}")
    private String emailVerificationLink;

    @Transactional
    public void issueTokenByEmail(@NotBlank @Email String email, String nickname,
                                  @NotNull TokenType tokenType) throws Exception {
        String token = createToken(email, tokenType);
        publishEventForSendingTokenOverEmail(token, email, nickname, tokenType);
    }

    @Transactional
    public void issueTokenByEmail(@NotNull EntityId userId, @NotBlank @Email String email,
                                  String nickname, @NotNull TokenType tokenType) throws Exception {
        String token = createToken(userId, tokenType);
        publishEventForSendingTokenOverEmail(token, email, nickname, tokenType);
    }

    @Transactional
    public String createToken(String email, TokenType tokenType) throws Exception {
        var identity = userAttributesQueryService.findUserIdentityIdByEmail(email);
        return createToken(new EntityId(identity.id()), tokenType);
    }

    private String createToken(EntityId userId, TokenType tokenType) throws Exception {
        Instant expiresAt = Instant.now().plusSeconds(tokenExpirationSeconds);

       String rawToken=" ";//this is added because of loop.

       var numberOfLoopsBeforeAmountStartsToBeSuspicious=5;
       int i;

        for( i=0; i<numberOfLoopsBeforeAmountStartsToBeSuspicious;i++) {

           rawToken = tokenProvider.generateToken();
           var hash = tokenProvider.hashToken(rawToken);

           var token = new OneTimeToken(userId, hash, expiresAt, tokenType);

           try {
               oneTimeTokenRepository.save(token);
           }
           catch (DataIntegrityViolationException ex) {
              if(isUniqueConstraint(ex))
                 continue;
              else{
                  throw ex;
              }
           }

           break;
       }

        if (i==numberOfLoopsBeforeAmountStartsToBeSuspicious) {
            throw new Exception("Backend couldn't generate unique hash");
        }

        return rawToken;
    }


    public void publishEventForSendingTokenOverEmail(String token,
                                                      String email,
                                                      String nickname,
                                                      TokenType tokenType) {

        String subject = subjectForTokenType(tokenType);
        String body = messageBodyForTokenType(tokenType);
        String link = linkForTokenType(tokenType, token);

        if (nickname==null){
            nickname="";
        }

        var introduction="Hi "+ nickname +",\n" +
                "\n" + messageIntroductionForTokenType(tokenType);


        eventPublisher.publishEvent(new EmailSendingRequestedEvent(
                new EmailArgumentDto(
                        email,
                        subject,
                        introduction,
                        body,
                        link
                )
        ));
    }

    private String subjectForTokenType(TokenType tokenType) {

        return switch(tokenType) {
            case TokenType.PASSWORD_RESET -> "Hobist account password reset";
            case TokenType.EMAIL_VERIFICATION-> "Hobist account email verification";
        };
    }

    private String messageIntroductionForTokenType(TokenType tokenType) {

        return switch(tokenType) {
           case  TokenType.PASSWORD_RESET ->  "We received a request to reset the password associated with your account.\n"+
                "To create a new password, please click the button below.";
            case TokenType.EMAIL_VERIFICATION -> "Thank you for joining our platform. To continue with your account set up please click the button below.";
       };
    }

    private String messageBodyForTokenType(TokenType tokenType) {
        return switch(tokenType) {
            case TokenType.PASSWORD_RESET -> "If you did not request a password reset, you can safely ignore this email." +
               " Your current password will remain unchanged.";
            case TokenType.EMAIL_VERIFICATION -> "If you did not sign up for Hobist, you can safely ignore this email.";
        };
    }

    private String linkForTokenType(TokenType tokenType, String token) {
        String path = switch (tokenType) {
            case PASSWORD_RESET -> passwordResetLink;
            case EMAIL_VERIFICATION -> emailVerificationLink;
        };
        return frontendAddress + path + "?token=" + token;
    }

    private boolean isUniqueConstraint(DataIntegrityViolationException ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException && "23505".equals(sqlException.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
