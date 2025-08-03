import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RequestHandler {
    private final RequestParser requestParser;

    public RequestHandler(RequestParser requestParser) {
        this.requestParser = requestParser;
    }

    public String handle(String requestLine) {
        try {
            RequestParser.ParsedRequestLine parsedRequestLine = requestParser.parseRequestLine(requestLine);

            if (parsedRequestLine.target().equals("/")) {
                return "HTTP/1.1 200 OK\r\n\r\n";
            }

            String endpointPattern = "/echo/([^/]+)"; // The regex pattern
            Pattern compiledPattern = Pattern.compile(endpointPattern);
            Matcher matcher = compiledPattern.matcher(parsedRequestLine.target());

            if (matcher.matches()) {
                String match = matcher.group(1);

                return String.format("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: %s\r\n\r\n%s",
                        match.length(),
                        match
                );
            }

            return "HTTP/1.1 404 Not Found\r\n\r\n";
        } catch (Exception e) {
            return "HTTP/1.1 400 Bad Request \r\n\r\n";
        }
    }
}
