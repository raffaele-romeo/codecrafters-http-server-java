import interceptor.GzipInterceptor;
import interceptor.InterceptorChain;
import model.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class HttpResponseProcessor {
    private final InterceptorChain interceptorChain;

    public HttpResponseProcessor(InterceptorChain interceptorChain) {
        this.interceptorChain = interceptorChain;
    }

    public HttpResponseProcessor() {
        this(new InterceptorChain(List.of(new GzipInterceptor())));
    }

    public FormattedResponse process(HttpRequest request, HttpResponse response) throws IOException {
        interceptorChain.intercept(request, response);

        response.setHeader(HeaderKeys.ContentType, response.getContentType().getValue());
        response.setHeader(HeaderKeys.ContentLength, String.valueOf(response.getResponseBody().length));
        request.getHeader(HeaderKeys.Connection).ifPresent(connectionHeader -> response.setHeader(HeaderKeys.Connection, connectionHeader));

        String headerString = buildHeaderString(response.getStatusCode(), response.getHeaders());

        return new FormattedResponse(headerString, response.getResponseBody());
    }

    private String buildHeaderString(StatusCode statusCode, Map<String, String> headers) {
        StringBuilder sb = new StringBuilder();
        sb.append("HTTP/1.1 ").append(statusCode.getStatus()).append("\r\n");

        headers.forEach((key, value) ->
                sb.append(key).append(": ").append(value).append("\r\n"));

        sb.append("\r\n");
        return sb.toString();
    }
}
