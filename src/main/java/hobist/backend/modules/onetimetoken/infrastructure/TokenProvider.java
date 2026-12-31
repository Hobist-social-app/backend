package hobist.backend.modules.onetimetoken.infrastructure;


import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Component
public class TokenProvider {

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateToken() {
        var bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return HexFormat.of().formatHex(bytes);
    }

    public String hashToken(String token) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");

            var hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean areHashesMatching(String token,String hash){
        var newHash=hashToken(token);

        return MessageDigest.isEqual(hash.getBytes(StandardCharsets.US_ASCII), newHash.getBytes(StandardCharsets.US_ASCII));
    }

}
