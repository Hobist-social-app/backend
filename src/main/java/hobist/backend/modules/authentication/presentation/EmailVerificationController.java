package hobist.backend.modules.authentication.presentation;

import hobist.backend.modules.authentication.application.commands.EmailVerificationService;
import hobist.backend.modules.authentication.presentation.dtos.emailverification.EmailVerificationRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/email-verification")
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    @PostMapping
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody EmailVerificationRequestDto request) {
        emailVerificationService.verifyEmail(request.token());
        return ResponseEntity.noContent().build();
    }
}
