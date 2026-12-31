package hobist.backend.shared.infrastructure.email;

import hobist.backend.shared.infrastructure.email.events.EmailSendingRequestedEvent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.validation.annotation.Validated;

@Component
@RequiredArgsConstructor
@Slf4j
@Validated
public class EmailSendingRequestedEventListener {

    private final Mailing mailing;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onEmailSendingRequested(@Valid @NotNull EmailSendingRequestedEvent event) {

        // TODO: after notification module is added, handle this try catch better with notification.
        try {
            mailing.sendMail(event.email());
        } catch (RuntimeException exception) {
            log.error("Failed to send requested email.", exception);
        }
    }
}
