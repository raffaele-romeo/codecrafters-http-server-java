
import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
    private final byte[] EMPTY_RESPONSE_BODY = new byte[]{};

    private final StatusCode statusCode;
    private final ContentType contentType;
    private final Map<String, String> headers = new HashMap<>();

    private byte[] responseBody;

    public HttpResponse(StatusCode statusCode, byte[] responseBody, ContentType contentType) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.contentType = contentType;
    }

    public HttpResponse(StatusCode statusCode, byte[] responseBody) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.contentType = ContentType.TEXT_PLAIN;
    }

    public HttpResponse(StatusCode statusCode) {
        this.statusCode = statusCode;
        this.responseBody = EMPTY_RESPONSE_BODY;
        this.contentType = ContentType.TEXT_PLAIN;
    }

    public void setResponseBody(byte[] responseBody) {
        this.responseBody = responseBody;
    }

    public byte[] getResponseBody() {
        return responseBody;
    }

    public void setHeader(String name, String value) {
        headers.put(name, value);
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public ContentType getContentType() {
        return contentType;
    }

    public StatusCode getStatusCode() {
        return statusCode;
    }
}
