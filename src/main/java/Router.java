public class Router {
    private Router() {}

    public static String handle(RequestParser.HttpRequest httpRequest) {
        var path = httpRequest.requestLine().path();

        var response = switch (path) {
            case "/" -> new HttpResponse(StatusCode.OK, "");
            case String s when s.startsWith("/echo/") -> {
                String echoString = s.substring("/echo/".length());
                yield new HttpResponse(StatusCode.OK, echoString);
            }
            case "/user-agent" -> {
                var responseBody = httpRequest.headers().getOrDefault("User-Agent", "");
                yield new HttpResponse(StatusCode.OK, responseBody);
            }
            default -> new HttpResponse(StatusCode.NOT_FOUND, "");
        };

        return response.make();
    }
}
