package hobist.backend.modules.onetimetoken.application.querys;

import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.onetimetoken.infrastructure.OneTimeTokenRepository;
import hobist.backend.modules.onetimetoken.infrastructure.TokenProvider;
import hobist.backend.shared.domain.exceptions.InvalidArgumentException;
import hobist.backend.shared.domain.exceptions.ResourceNotFoundException;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@Service
@Validated
public class OneTimeTokenFetchingService {
    private final OneTimeTokenRepository oneTimeTokenRepository;
    private final TokenProvider tokenProvider;

    @Transactional
    public void fetchTokenAndConsume(@NotBlank String rawToken,@NotNull TokenType expectedType) {

        var hash = tokenProvider.hashToken(rawToken);
        var token = oneTimeTokenRepository.findByHashAndTokenType(hash, expectedType)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found"));

       token.consume(expectedType);
    }
}
