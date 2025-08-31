import java.util.Map;

public class HttpResponse {
    private final StatusCode statusCode;
    private final byte[] responseBody;
    private final ContentType contentType;

    public HttpResponse(StatusCode statusCode, byte[] responseBody, ContentType contentType) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.contentType = contentType;
    }

    public String make(Map<String, String> headers) {
        if (responseBody == null || responseBody.length == 0) {
            return String.format("HTTP/1.1 %s%s\r\n\r\n", statusCode.getStatus(), maybeAddEncodingHeader(headers));
        }

        return String.format("HTTP/1.1 %s\r\nContent-Type: %s\r\nContent-Length: %s%s\r\n\r\n%s",
                statusCode.getStatus(),
                contentType.getValue(),
                responseBody.length,
                maybeAddEncodingHeader(headers),
                new String(responseBody)
        );
    }

    private String maybeAddEncodingHeader(Map<String, String> headers) {
        if (headers.containsKey(HeaderKeys.AcceptEncoding)) {
            var acceptEncoding = headers.get(HeaderKeys.AcceptEncoding);

            if (acceptEncoding.equals("gzip")) {
                return String.format("\r\nContent-Encoding: %s", acceptEncoding);
            }
        }

        return "";
    }
}
