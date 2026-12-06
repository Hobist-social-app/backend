package hobist.backend.modules.users.infrastructure.user.RepoDtos;

import hobist.backend.modules.users.domain.user.valueobjects.Email;
import hobist.backend.modules.users.domain.user.valueobjects.Nickname;
import hobist.backend.shared.domain.valueobjects.EntityId;

public record UserIdentityRepoDto(
        EntityId id,
        Nickname nickname,
        Email email
) {
}
