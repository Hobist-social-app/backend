package hobist.backend.modules.users.application.dtos;

import java.util.UUID;

public record UserIdentityServiceDto(
        UUID id,
        String nickname,
        String email
) {
}
