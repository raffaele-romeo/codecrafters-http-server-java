package interceptor;

import model.HeaderKeys;
import model.HttpRequest;
import model.HttpResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

public class GzipInterceptor implements Interceptor {

    @Override
    public void intercept(HttpRequest request, HttpResponse response, InterceptorChain chain) {
        var maybeAcceptEncodingHeader = request.getHeader(HeaderKeys.AcceptEncoding);

        var shouldCompress = maybeAcceptEncodingHeader
                .map(header -> header.contains("gzip"))
                .orElse(false);

        if (shouldCompress) {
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
            throw new Interceptor.InterceptorException(e);
        }
    }
}
