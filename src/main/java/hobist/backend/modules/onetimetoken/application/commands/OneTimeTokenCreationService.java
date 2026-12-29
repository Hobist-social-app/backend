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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.Instant;

@RequiredArgsConstructor
@Service
@Slf4j
public class OneTimeTokenCreationService {

    private final UserAttributesQueryService userAttributesQueryService;
    private final OneTimeTokenRepository oneTimeTokenRepository;
    private final TokenProvider tokenProvider;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${frontend.address}")
    private String frontendAddress;

    @Value("${frontend.passwordresetlink}")
    private String passwordResetLink;

    @Transactional
    public String createToken(String email, Instant expiresAt, TokenType tokenType) throws Exception {

       String rawToken=" ";//this is added because of loop.

       var numberOfLoopsBeforeAmountStartsToBeSuspicious=5;
       int i;

        for( i=0; i<numberOfLoopsBeforeAmountStartsToBeSuspicious;i++) {

           rawToken = tokenProvider.generateToken();
           var hash = tokenProvider.hashToken(rawToken);

           var identity = userAttributesQueryService.findUserIdentityIdByEmail(email);

           var token = new OneTimeToken(new EntityId(identity.id()), hash, expiresAt, tokenType);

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

        if (nickname.isEmpty()){
            nickname="";
        }

        var introduction="Hi "+ nickname +",\n" +
                "\n" + messageIntroductionForTokenType(tokenType);


        eventPublisher.publishEvent(new EmailSendingRequestedEvent(
                new EmailArgumentDto(
                       email,
                       subjectForTokenType(tokenType),
                       introduction,
                       messageBodyForTokenType(tokenType),
                        frontendAddress+passwordResetLink+"?token="+token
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
            case TokenType.EMAIL_VERIFICATION -> "";
        };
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
