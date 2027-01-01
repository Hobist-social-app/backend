package hobist.backend.modules.authentication.presentation;

import hobist.backend.modules.authentication.application.commands.PasswordResetService;
import hobist.backend.modules.authentication.presentation.dtos.passwordreset.PasswordResetRequestDto;
import hobist.backend.modules.authentication.presentation.dtos.passwordreset.PasswordResetConfirmationDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/password-reset")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @PostMapping("/request")
    public ResponseEntity<Void> requestReset(@Valid @RequestBody PasswordResetRequestDto request) throws Exception {

        passwordResetService.requestReset(request.email());

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody PasswordResetConfirmationDto request) {
        passwordResetService.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
}
