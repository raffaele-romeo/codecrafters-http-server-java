import java.util.stream.Stream;

public class RequestParser {
    ParsedRequestLine parseRequestLine(String input) {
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

        return new ParsedRequestLine(method, target, version);
    }

    Header parseHeader (String input) {
        var header = input.split("\\s+");

        Stream.of(header).forEach(System.out::println);

        if (header.length != 2) {
            throw new RequestParsingException("Wrong format for header line");
        }

        return new Header(header[0].replace(":", ""), header[1]);
    }

    public record Header(String key, String value){}

    public record ParsedRequestLine(String method, String target, String version) {
    }

    public static class RequestParsingException extends RuntimeException {
        RequestParsingException(String message, Throwable throwable) {
            super(message, throwable);
        }

        RequestParsingException(String message) {
            super(message);
        }
    }

}