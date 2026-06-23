package http;

import Db.UserService;
import Tools.JsonUtil;
import Tools.JwtUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import entities.User;
import entities.UserDto;

import java.io.IOException;

public class AuthHandler implements HttpHandler {
    private final UserService userService;

    public AuthHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        if (!method.equalsIgnoreCase("POST")) {
            HttpResponseGenerator.sendError(exchange, 405, "POST expected");
            return;
        }

        try {
            String json = HttpResponseGenerator.readBody(exchange);

            User auth = JsonUtil.fromJson(json, User.class);

            String username = auth.getUsername();
            String password = auth.getPassword();

            User user = userService.authenticate(username, password);
            if (user == null) {
                HttpResponseGenerator.sendError(exchange, 401, "Invalid credentials");
                return;
            }

            String token = JwtUtil.generateToken(user.getUsername());
            UserDto dto = new UserDto(token, user.getUsername());

            HttpResponseGenerator.sendJson(exchange, 200, dto);
        } catch (IllegalArgumentException e) {
            HttpResponseGenerator.sendError(exchange, 400, e.getMessage());
        } catch (RuntimeException e) {
            HttpResponseGenerator.sendError(exchange, 409, e.getMessage());
        }
    }
}
