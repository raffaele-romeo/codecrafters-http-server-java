package model;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public record FormattedResponse(String headers, byte[] body) {
    public void writeTo(OutputStream outputStream) throws IOException {
        outputStream.write(headers.getBytes(StandardCharsets.UTF_8));
        outputStream.write(body);
        outputStream.flush();
    }
}
