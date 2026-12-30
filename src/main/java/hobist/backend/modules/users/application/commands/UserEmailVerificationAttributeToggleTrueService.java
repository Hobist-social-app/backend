package hobist.backend.modules.users.application.commands;

import hobist.backend.modules.users.infrastructure.user.UserRepository;
import hobist.backend.shared.domain.exceptions.ResourceNotFoundException;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
public class UserEmailVerificationAttributeToggleTrueService {

    private final UserRepository userRepository;

    @Transactional
    public void markEmailVerified(@NotNull EntityId userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.markEmailVerified();
    }
}
