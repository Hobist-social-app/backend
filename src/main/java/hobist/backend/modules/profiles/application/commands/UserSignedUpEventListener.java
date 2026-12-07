package hobist.backend.modules.profiles.application.commands;

import hobist.backend.modules.profiles.domain.userpreferences.UserPreferences;
import hobist.backend.modules.profiles.infrastructure.userpreferences.UserPreferencesRepository;
import hobist.backend.modules.users.domain.user.events.UserSignedUpEvent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@RequiredArgsConstructor
@Validated
public class UserSignedUpEventListener {

    private final UserPreferencesRepository userPreferencesRepository;

   @EventListener
    public void onUserSignedUp(@Valid @NotNull UserSignedUpEvent event) {

    var userPreferences=new UserPreferences(event.userId());

    userPreferencesRepository.save(userPreferences);
   }

}