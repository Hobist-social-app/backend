package hobist.backend.modules.users.presentation;

import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenCreationService;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.users.domain.user.Exceptions.EmailNotVerifiedException;
import hobist.backend.modules.users.domain.user.Exceptions.UserBannedException;
import hobist.backend.modules.users.domain.user.Exceptions.UserDeletedException;
import hobist.backend.shared.infrastructure.email.dtos.EmailArgumentDto;
import hobist.backend.shared.infrastructure.email.events.EmailSendingRequestedEvent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
@Validated
public class UserDomainExceptionHandler {

    private final OneTimeTokenCreationService oneTimeTokenCreationService;

    @ExceptionHandler(UserBannedException.class)
    public ResponseEntity<String> handleBannedUser(UserBannedException ex) {

        log.error("Unexpected error while processing request", ex);

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();

    }

    @ExceptionHandler(UserDeletedException.class)
    public ResponseEntity<String> handleDeletedUser(UserDeletedException ex) {

        log.error("Unexpected error while processing request", ex);

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();

    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<String> handleEmailNotVerifiedException(EmailNotVerifiedException ex) throws Exception {

        log.error("Unexpected error while processing request", ex);

        oneTimeTokenCreationService.issueTokenByEmail(ex.email, null, TokenType.EMAIL_VERIFICATION);

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body("Pleas verify your email before continuing. Check your email address and try again.");
    }

}
