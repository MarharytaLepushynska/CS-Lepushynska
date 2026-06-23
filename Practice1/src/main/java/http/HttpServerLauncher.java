package http;

import Db.StorageService;
import Db.UserService;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class HttpServerLauncher {
    private static final StorageService storageService = new StorageService();
    private static final UserService userService = new UserService();
    private HttpServer server;

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        server.setExecutor(Executors.newFixedThreadPool(20));

        server.createContext("/login", new AuthHandler(userService));

        HttpContext poductsContext = server.createContext("/products", new ProductsHandler(storageService));
        poductsContext.setAuthenticator(new JwtAuthenticator());

        server.start();
        System.out.println("Http сервер запущено на порту: " + port);
    }

    public void stop() {
        if(server != null) {
            server.stop(0);
        }
    }
}
