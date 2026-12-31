package hobist.backend.shared.infrastructure.email;

import hobist.backend.shared.infrastructure.email.dtos.EmailArgumentDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@Component
@Validated
public class Mailing {

    private final JavaMailSender mailSender;

    public void sendMail(@Valid @NotNull EmailArgumentDto emailArgumentDto) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(emailArgumentDto.to());
        message.setSubject(emailArgumentDto.subject());
        message.setText(
                emailArgumentDto.emailIntroduction()+"\n\n"
                +(emailArgumentDto.link()==null ? " " : emailArgumentDto.link())+"\n"+
                 emailArgumentDto.emailBody()
                + "\n\nBest regards,\n" +
                        "The Hobist Team");

        mailSender.send(message);
    }
}
