package hobist.backend.modules.authentication.application.commands;

import hobist.backend.modules.authentication.application.interfaces.TokenBasedAuthenticationService;
import hobist.backend.modules.authentication.application.mapper.UserSignUpTokenMapper;
import hobist.backend.modules.onetimetoken.application.commands.OneTimeTokenCreationService;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.users.application.dtos.SignUpRequestDto;
import hobist.backend.modules.authentication.presentation.dtos.signup.SignUpResponseDto;
import hobist.backend.modules.users.application.commands.UserCreationService;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@Service
@Validated
public class RegistrationService {

    private final UserCreationService userCreationService;
    private final TokenBasedAuthenticationService authenticationService;
    private final UserSignUpTokenMapper mapper;
    private final OneTimeTokenCreationService oneTimeTokenCreationService;

    @Transactional(rollbackOn =  Exception.class)
    public SignUpResponseDto singUp(@Valid @NotNull SignUpRequestDto dto) throws Exception {

        var serviceResponse= userCreationService.signUp(dto);

        oneTimeTokenCreationService.issueTokenByEmail(new EntityId(serviceResponse.id()),
                serviceResponse.email(), serviceResponse.nickname(), TokenType.EMAIL_VERIFICATION);

        var dataForTokenDto = mapper.toDataForTokenDto(serviceResponse);

        String jwtToken =authenticationService.generateToken(dataForTokenDto);

        return new SignUpResponseDto(jwtToken);
    }
}
