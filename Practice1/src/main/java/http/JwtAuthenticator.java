package http;

import Tools.JwtUtil;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.sun.net.httpserver.Authenticator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpPrincipal;

import java.util.List;

public class JwtAuthenticator extends Authenticator {

    @Override
    public Result authenticate(HttpExchange exch) {

        List<String> values = exch.getRequestHeaders().get("Authorization");
        if(values == null || values.isEmpty()) {
            return new Failure(401);
        }

        String[] parts = values.getFirst().split(" ");
        if (parts.length != 2 || !parts[0].equals("Bearer")) {
            return new Failure(401);
        }

        String token = parts[1];

        try {
            DecodedJWT decodedJWT = JwtUtil.verifyTocken(token);
            String username = JwtUtil.extractUsername(decodedJWT);

            return new Success(new HttpPrincipal(username, "ADMIN"));
        } catch (JWTVerificationException e) {
            return new Failure(401);
        }

    }
}
