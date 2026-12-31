package hobist.backend.shared.infrastructure.email.events;

import hobist.backend.shared.infrastructure.email.dtos.EmailArgumentDto;

import java.util.Objects;

public record EmailSendingRequestedEvent(EmailArgumentDto email) {

    public EmailSendingRequestedEvent {
        Objects.requireNonNull(email, "Email arguments are required.");
    }
}
