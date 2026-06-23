package http;

import Db.StorageService;
import Tools.JsonUtil;
import Tools.Product;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;

public class ProductsHandler implements HttpHandler {
    private final StorageService storageService;

    public ProductsHandler (StorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String[] segments = path.split("/");

        if (segments.length == 3 && method.equals("GET")) {
            int productId = Integer.parseInt(segments[2]);

            Product product = storageService.findById(productId);
            if (product == null) {
                HttpResponseGenerator.sendError(exchange, 404, "Product not found");
                return;
            }

            HttpResponseGenerator.sendJson(exchange, 200, product);
            return;
        }

        if(segments.length == 2 && method.equals("PUT")) {
            String json = HttpResponseGenerator.readBody(exchange);
            Product product = JsonUtil.fromJson(json, Product.class);

            Product created = storageService.insert(product);
            if (created == null) {
                HttpResponseGenerator.sendError(exchange, 409, "Product already exists");
                return;
            }

            HttpResponseGenerator.sendJson(exchange, 201, created);
            return;
        }

        if(segments.length == 3 && method.equals("POST")) {
            int id = Integer.parseInt(segments[2]);

            Product product = storageService.findById(id);
            if(product == null) {
                HttpResponseGenerator.sendError(exchange, 404, "Product not found");
                return;
            }

            String json = HttpResponseGenerator.readBody(exchange);
            Product updated = JsonUtil.fromJson(json, Product.class);

            updated.setId(id);

            storageService.update(updated);
            HttpResponseGenerator.sendJson(exchange, 200, updated);
            return;
        }

        if(segments.length == 3 && method.equals("DELETE")) {
            int id = Integer.parseInt(segments[2]);

            Product product = storageService.findById(id);
            if(product == null) {
                HttpResponseGenerator.sendError(exchange, 404, "Product not found");
                return;
            }

            storageService.deleteById(id);
            HttpResponseGenerator.sendJson(exchange, 200, Map.of("message", "Product was deleted"));
            return;
        }

        HttpResponseGenerator.sendError(exchange, 405, "Method not allowed");
    }
}
