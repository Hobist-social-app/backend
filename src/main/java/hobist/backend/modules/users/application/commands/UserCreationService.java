package hobist.backend.modules.users.application.commands;

import hobist.backend.modules.users.application.dtos.UserSignUpServiceResponseDto;
import hobist.backend.modules.users.domain.user.User;
import hobist.backend.modules.users.domain.user.events.UserSignedUpEvent;
import hobist.backend.modules.users.infrastructure.user.UserRepository;
import hobist.backend.modules.users.application.dtos.SignUpRequestDto;
import hobist.backend.shared.domain.exceptions.InvalidArgumentException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.AbstractValidatingPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;


@RequiredArgsConstructor
@Service
@Validated
public class UserCreationService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AbstractValidatingPasswordEncoder passwordEncoder;

    @Transactional
    @CacheEvict(value = "userId", key = "#result.email()")
    public UserSignUpServiceResponseDto signUp(@Valid @NotNull SignUpRequestDto dto) throws InvalidArgumentException {


        if ( dto.rawPassword()==null || dto.rawPassword().isBlank()){
            throw new InvalidArgumentException("Password is required!");
        }
       var hash=passwordEncoder.encode(dto.rawPassword());

        var user=new User(
                dto.nickname()
                ,dto.phone()
                ,dto.email()
                ,hash);

        userRepository.save(user);

       eventPublisher.publishEvent(new UserSignedUpEvent(user.getId().id(), Instant.now()));// Creates default user prefrences (table in db)

        return new UserSignUpServiceResponseDto(user.getId().id()
                ,user.getNickname().nickname()
                ,user.getEmail().email()
                ,user.getRole().toString());
    };

}
