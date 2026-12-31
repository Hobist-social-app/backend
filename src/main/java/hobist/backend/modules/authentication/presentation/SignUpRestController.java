package hobist.backend.modules.authentication.presentation;

import hobist.backend.modules.authentication.application.commands.RegistrationService;
import hobist.backend.modules.users.application.dtos.SignUpRequestDto;
import hobist.backend.modules.authentication.presentation.dtos.signup.SignUpResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/signup")
@Validated
public class SignUpRestController {

    private final RegistrationService registrationService;

    @PostMapping
    public ResponseEntity<SignUpResponseDto> signUp(@Valid @RequestBody SignUpRequestDto dto)throws  Exception {

       var response= registrationService.singUp(dto);

       return ResponseEntity
               .status(HttpStatus.CREATED)
               //.body(response); For now there will be no jwt authentication on singup (only on log in)
               .build();

    }
}
