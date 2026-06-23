import http.HttpServerLauncher;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServerLauncher launcher = new HttpServerLauncher();
        launcher.start(8080);
    }
}
