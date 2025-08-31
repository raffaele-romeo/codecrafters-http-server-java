
public class HttpResponse {
    private final StatusCode statusCode;
    private final byte[] responseBody;
    private final ContentType contentType;

    public HttpResponse(StatusCode statusCode, byte[] responseBody, ContentType contentType) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.contentType = contentType;
    }

    public String make() {
        if (responseBody == null || responseBody.length == 0) {
            return String.format("HTTP/1.1 %s\r\n\r\n", statusCode.getStatus());
        }

        return String.format("HTTP/1.1 %s\r\nContent-Type: %s\r\nContent-Length: %s\r\n\r\n%s",
                statusCode.getStatus(),
                contentType.getValue(),
                responseBody.length,
                new String(responseBody)
        );
    }
}
