import java.nio.charset.StandardCharsets;

public class HttpResponse {
    private final StatusCode statusCode;
    private final String responseBody;

    public HttpResponse(StatusCode statusCode, String responseBody) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public String make() {
        if (responseBody.isBlank()) {
            return String.format("HTTP/1.1 %s\r\n\r\n", statusCode.getStatus());
        }

        return String.format("HTTP/1.1 %s\r\nContent-Type: text/plain\r\nContent-Length: %s\r\n\r\n%s",
                statusCode.getStatus(),
                responseBody.getBytes(StandardCharsets.UTF_8).length,
                responseBody
        );
    }
}
