import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;

public class RequestParser {
    private RequestParser() {}

    public static HttpRequest parseFromSocket(BufferedReader in) {
        try {
            String requestLine = in.readLine();

            if (requestLine == null) {
                // Handle closed connection
                return null;
            }

            RequestParser.RequestLine parsedRequestLine = parseRequestLine(requestLine);

            var header = in.readLine();
            var parsedHeaders = new HashMap<String, String>();

            while (header != null && !header.isBlank()) {
                var parsedHeader = parseHeader(header);

                parsedHeaders.put(parsedHeader.key, parsedHeader.value);

                header = in.readLine();
            }

            return new HttpRequest(parsedRequestLine, parsedHeaders);
        } catch (IOException e) {
            throw new RequestParsingException(e);
        }
    }

    private static RequestLine parseRequestLine(String input) {
        var requestLineElems = input.split("\\s+");

        if (requestLineElems.length < 2) {
            throw new RequestParsingException("Wrong format for request line");
        }

        String method = requestLineElems[0];
        String target = requestLineElems[1];
        String version = "HTTP/1.1"; // Assume 1.1 unless specified

        if (requestLineElems.length == 3) {
            version = requestLineElems[2];
        }

        return new RequestLine(method, target, version);
    }

    private static Header parseHeader(String input) {
        int colonIndex = input.indexOf(":");
        if (colonIndex == -1) {
            throw new RequestParsingException("Wrong format for header line");
        }

        String key = input.substring(0, colonIndex).trim();
        String value = input.substring(colonIndex + 1).trim();

        return new Header(key, value);
    }

    public record Header(String key, String value) {
    }

    public record RequestLine(String method, String path, String version) {
    }

    public record HttpRequest(RequestLine requestLine, Map<String, String> headers) {
    }

    public static class RequestParsingException extends RuntimeException {
        RequestParsingException(String message) {
            super(message);
        }

        RequestParsingException(Throwable throwable) {
            super(throwable);
        }
    }

}