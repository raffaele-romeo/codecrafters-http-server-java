import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

public class GzipInterceptor implements Interceptor {

    @Override
    public void intercept(RequestParser.HttpRequest request, HttpResponse response, InterceptorChain chain) {
        if (shouldCompress(request.headers())) {
            response.setResponseBody(compress(response.getResponseBody()));
            response.setHeader(HeaderKeys.ContentEncoding, "gzip");
        }

        chain.intercept(request, response);
    }

    public byte[] compress(byte[] data) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
                gzipOut.write(data);
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new InterceptorException(e);
        }
    }

    private boolean shouldCompress(Map<String, String> headers) {
        String acceptEncoding = headers.get(HeaderKeys.AcceptEncoding);
        return acceptEncoding != null && acceptEncoding.contains("gzip");
    }
}
