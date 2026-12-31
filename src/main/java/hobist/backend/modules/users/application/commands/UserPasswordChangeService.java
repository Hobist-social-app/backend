package hobist.backend.modules.users.application.commands;

import hobist.backend.modules.users.infrastructure.user.UserRepository;
import hobist.backend.shared.domain.exceptions.ResourceNotFoundException;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.AbstractValidatingPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
public class UserPasswordChangeService {

    private final UserRepository userRepository;
    private final AbstractValidatingPasswordEncoder passwordEncoder;

    @Transactional
    public void changePassword(@NotNull EntityId userId, @NotBlank String newPassword) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.changePassword(passwordEncoder.encode(newPassword));
    }
}
