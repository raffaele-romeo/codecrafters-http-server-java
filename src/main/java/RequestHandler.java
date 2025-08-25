import java.util.List;

public class RequestHandler {
    private final RequestParser requestParser;

    public RequestHandler(RequestParser requestParser) {
        this.requestParser = requestParser;
    }

    public String handle(RequestParser.ParsedRequestLine requestLine, List<RequestParser.Header> headers) {
        try {

            if (requestLine.target().equals("/")) {
                return "HTTP/1.1 200 OK\r\n\r\n";
            }

            var prefix = "/echo/";
            if (requestLine.target().startsWith(prefix)) {
                var responseBody = requestLine.target().substring(prefix.length());

                return String.format("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: %s\r\n\r\n%s",
                        responseBody.length(),
                        responseBody
                );
            }

            if(requestLine.target().equals("/user-agent")) {
                var maybeUserAgent = headers.stream().filter(header -> header.key().equals("User-Agent")).findFirst();

                var responseBody = maybeUserAgent.map(RequestParser.Header::value).orElse("");

                return String.format("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: %s\r\n\r\n%s",
                        responseBody.length(),
                        responseBody
                );
            }

            return "HTTP/1.1 404 Not Found\r\n\r\n";
        } catch (Exception e) {
            System.out.printf("Failed to handle request. Cause: %s%n", e.getMessage());
            return "HTTP/1.1 400 Bad Request \r\n\r\n";
        }
    }
}
