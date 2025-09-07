import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class RequestParser {
    private RequestParser() {
    }

    public static HttpRequest parseFromSocket(BufferedReader in) {
        try {
            String requestLine = in.readLine();

            if (requestLine == null) {
                // Handle closed connection
                return null;
            }

            RequestParser.RequestLine parsedRequestLine = parseRequestLine(requestLine);

            var parsedHeaders = parseRequestHeaders(in);

            byte[] parsedBody = null;
            if (parsedHeaders.containsKey(HeaderKeys.ContentLength)) {
                parsedBody = parseRequestBody(in, parseContentLength(parsedHeaders.get(HeaderKeys.ContentLength)));
            }

            return new HttpRequest(parsedRequestLine, parsedHeaders, parsedBody);
        } catch (IOException e) {
            throw new RequestParsingException(e);
        }
    }

    private static int parseContentLength(String contentLengthStr) {
        try {
            int contentLength = Integer.parseInt(contentLengthStr);
            if (contentLength < 0) {
                throw new RequestParsingException("Content-Length cannot be negative");
            }
            return contentLength;
        } catch (NumberFormatException e) {
            throw new RequestParsingException("Invalid Content-Length: " + contentLengthStr);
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

    private static Map<String, String> parseRequestHeaders(BufferedReader in) throws IOException {
        String headerLine;
        var parsedHeaders = new HashMap<String, String>();

        while ((headerLine = in.readLine()) != null && !headerLine.isBlank()) {
            var parsedHeader = parseHeader(headerLine);

            parsedHeaders.put(parsedHeader.key, parsedHeader.value);
        }

        return parsedHeaders;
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

    private static byte[] parseRequestBody(BufferedReader in, int contentLength) throws IOException {
        if (contentLength == 0) {
            return new byte[0];
        }

        char[] charBuffer = new char[contentLength];
        int totalRead = 0;

        // Handle partial reads
        while (totalRead < contentLength) {
            int bytesRead = in.read(charBuffer, totalRead, contentLength - totalRead);
            if (bytesRead == -1) {
                throw new RequestParsingException("Unexpected end of stream while reading body");
            }
            totalRead += bytesRead;
        }

        return new String(charBuffer).getBytes(StandardCharsets.UTF_8);
    }

    public record Header(String key, String value) {
    }

    public record RequestLine(String method, String path, String version) {
    }

    public record HttpRequest(RequestLine requestLine, Map<String, String> headers, byte[] requestBody) {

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