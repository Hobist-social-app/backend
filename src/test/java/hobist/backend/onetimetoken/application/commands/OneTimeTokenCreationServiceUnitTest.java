package hobist.backend.onetimetoken.application.commands;

import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenCreationService;
import hobist.backend.modules.onetimetoken.domain.OneTimeToken;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.onetimetoken.infrastructure.OneTimeTokenRepository;
import hobist.backend.modules.onetimetoken.infrastructure.TokenProvider;
import hobist.backend.modules.users.application.dtos.UserIdentityServiceDto;
import hobist.backend.modules.users.application.query.UserAttributesQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OneTimeTokenCreationServiceUnitTest {

    private final String email = "user@example.com";
    private final UUID userId = UUID.randomUUID();
    private static final long TOKEN_LIFETIME_SECONDS = 3600;
    private final TokenType tokenType = TokenType.PASSWORD_RESET;

    @Mock
    private UserAttributesQueryService userAttributesQueryService;
    @Mock
    private OneTimeTokenRepository repository;
    @Mock
    private TokenProvider tokenProvider;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @InjectMocks
    private OneTimeTokenCreationService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "tokenExpirationSeconds", TOKEN_LIFETIME_SECONDS);
        when(userAttributesQueryService.findUserIdentityIdByEmail(email))
                .thenReturn(new UserIdentityServiceDto(userId, "nickname", email));
        when(tokenProvider.generateToken()).thenReturn("first-token", "second-token");
        when(tokenProvider.hashToken(anyString()))
                .thenAnswer(invocation -> "hash-" + invocation.getArgument(0, String.class));
    }

    @Test
    void shouldSaveTokenHashAndReturnRawToken() throws Exception {
        Instant earliestExpiry = Instant.now().plusSeconds(TOKEN_LIFETIME_SECONDS);
        var rawToken = service.createToken(email, tokenType);

        var captor = ArgumentCaptor.forClass(OneTimeToken.class);
        verify(repository).save(captor.capture());
        var savedToken = captor.getValue();
        assertThat(rawToken).isEqualTo("first-token");
        assertThat(savedToken.getHash()).isEqualTo("hash-first-token");
        assertThat(savedToken.getUserId().id()).isEqualTo(userId);
        assertThat(savedToken.getExpiresAt()).isBetween(earliestExpiry, Instant.now().plusSeconds(TOKEN_LIFETIME_SECONDS));
        assertThat(savedToken.getTokenType()).isEqualTo(tokenType);
    }

    @Test
    void shouldGenerateAnotherTokenAfterUniqueConstraintViolation() throws Exception {
        when(repository.save(any(OneTimeToken.class)))
                .thenThrow(constraintViolation("23505"))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var rawToken = service.createToken(email, tokenType);

        var captor = ArgumentCaptor.forClass(OneTimeToken.class);
        verify(repository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(OneTimeToken::getHash)
                .containsExactly("hash-first-token", "hash-second-token");
        assertThat(rawToken).isEqualTo("second-token");
    }

    @Test
    void shouldThrowAfterFiveUniqueConstraintViolations() {
        when(repository.save(any(OneTimeToken.class))).thenThrow(constraintViolation("23505"));

        assertThatThrownBy(() -> service.createToken(email, tokenType))
                .isInstanceOf(Exception.class)
                .hasMessage("Backend couldn't generate unique hash");

        verify(tokenProvider, times(5)).generateToken();
        verify(repository, times(5)).save(any(OneTimeToken.class));
    }

    @Test
    void shouldPropagateForeignKeyViolationOnFirstAttempt() {
        var failure = constraintViolation("23503");
        when(repository.save(any(OneTimeToken.class))).thenThrow(failure);

        assertThatThrownBy(() -> service.createToken(email, tokenType))
                .isSameAs(failure);

        verify(tokenProvider).generateToken();
        verify(repository).save(any(OneTimeToken.class));
    }

    private DataIntegrityViolationException constraintViolation(String sqlState) {
        return new DataIntegrityViolationException("Insert failed",
                new SQLException("Constraint violation", sqlState));
    }
}
