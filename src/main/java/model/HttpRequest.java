package model;

import java.util.Map;
import java.util.Optional;

public record HttpRequest(RequestLine requestLine, Map<String, String> headers, byte[] requestBody) {
    public Optional<String> getHeader(String name) {
        return Optional.ofNullable(headers.get(name));
    }
}


