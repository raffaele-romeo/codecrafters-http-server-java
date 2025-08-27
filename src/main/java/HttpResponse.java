import java.nio.charset.StandardCharsets;

public class HttpResponse {
    private final StatusCode statusCode;
    private final String responseBody;
    private final ContentType contentType;

    public HttpResponse(StatusCode statusCode, String responseBody, ContentType contentType) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.contentType = contentType;
    }

    public String make() {
        if (responseBody.isBlank()) {
            return String.format("HTTP/1.1 %s\r\n\r\n", statusCode.getStatus());
        }

        return String.format("HTTP/1.1 %s\r\nContent-Type: %s\r\nContent-Length: %s\r\n\r\n%s",
                statusCode.getStatus(),
                contentType.getValue(),
                responseBody.getBytes(StandardCharsets.UTF_8).length,
                responseBody
        );
    }
}
