package Tools;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;

public class JwtUtil {
    private static final String SECRET = "secret-secret";
    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET);
    private static final long EXPIRATION = 24L * 1200000;

    public static String generateToken(String username) {
        return JWT.create()
                .withClaim("username", username)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION))
                .sign(ALGORITHM);
    }

    public static DecodedJWT verifyTocken(String tocken) throws JWTVerificationException {
        return JWT.require(ALGORITHM).build().verify(tocken);
    }

    public static String extractUsername(DecodedJWT decodedJWT) {
        return decodedJWT.getClaim("username").asString();
    }
}
