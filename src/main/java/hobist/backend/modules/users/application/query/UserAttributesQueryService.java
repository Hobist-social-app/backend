package hobist.backend.modules.users.application.query;

import hobist.backend.modules.users.application.dtos.UserIdentityServiceDto;
import hobist.backend.modules.users.domain.user.valueobjects.Email;
import hobist.backend.modules.users.infrastructure.user.UserRepository;
import hobist.backend.shared.domain.exceptions.ResourceNotFoundException;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;


@RequiredArgsConstructor
@Service
@Validated
public class UserAttributesQueryService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public boolean existsByEmail(@NotBlank String email) {
        return userRepository.existsByEmail(new Email(email));
    }

    @Cacheable(value="userEmail", key="#userId")
    @Transactional(readOnly = true)
    public String findEmailByUserId(@NotNull EntityId userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return user.getEmail().email();
    }

    @Cacheable(value="userNickname", key="#userId")
    @Transactional(readOnly = true)
    public String findNicknameByUserId(@NotNull EntityId userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return user.getNickname().nickname();
    }

    @Cacheable(value="userRole", key="#userId")
    @Transactional(readOnly = true)
    public String findRoleByUserId(@NotNull EntityId userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return user.getRole().name();
    }

    @Cacheable(value="userId", key="#email")
    @Transactional(readOnly = true)
    public UserIdentityServiceDto findUserIdentityIdByEmail(@NotBlank String email) {
        var identity= userRepository.findIdentityByEmail(
                        new Email(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));



        return new UserIdentityServiceDto(
                identity.id().id(),
                identity.nickname().nickname(),
                identity.email().email());
    }
}
