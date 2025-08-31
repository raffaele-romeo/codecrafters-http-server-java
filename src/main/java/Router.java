import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public class Router {
    private final ArgsParser.Args args;

    public Router(ArgsParser.Args args) {
        this.args = args;
    }

    private final byte[] EMPTY_RESPONSE_BODY = new byte[]{};

    public String handle(RequestParser.HttpRequest httpRequest) {
        var path = httpRequest.requestLine().path();
        var method = httpRequest.requestLine().method();
        var endpoint = method + " " + path;

        var response = switch (endpoint) {
            case "GET /" -> new HttpResponse(StatusCode.OK, EMPTY_RESPONSE_BODY, ContentType.TEXT_PLAIN);
            case String s when s.startsWith("GET /echo/") -> {
                String echoString = s.substring("GET /echo/".length());
                yield new HttpResponse(StatusCode.OK, echoString.getBytes(), ContentType.TEXT_PLAIN);
            }
            case "GET /user-agent" -> {
                var responseBody = httpRequest.headers().getOrDefault("User-Agent", "");
                yield new HttpResponse(StatusCode.OK, responseBody.getBytes(), ContentType.TEXT_PLAIN);
            }
            case String s when s.startsWith("GET /files/") -> {
                String fileName = s.substring("GET /files/".length());

                var responseBody = readFile(fileName);

                if (responseBody.isPresent()) {
                    yield new HttpResponse(StatusCode.OK, responseBody.get(), ContentType.OCTET_STREAM);
                } else {
                    yield new HttpResponse(StatusCode.NOT_FOUND, EMPTY_RESPONSE_BODY, ContentType.TEXT_PLAIN);
                }

            }
            case String s when s.startsWith("POST /files/") -> {
                String fileName = s.substring("GET /files/".length());

                writeFile(fileName, httpRequest.requestBody());

                yield new HttpResponse(StatusCode.CREATED, EMPTY_RESPONSE_BODY, ContentType.TEXT_PLAIN);
            }
            default -> new HttpResponse(StatusCode.NOT_FOUND, EMPTY_RESPONSE_BODY, ContentType.TEXT_PLAIN);
        };

        return response.make(httpRequest.headers());
    }

    private Optional<byte[]> readFile(String fileName) {
        return args.directory().flatMap(directory -> {
                    String fullPath = directory + fileName;
                    Path path = Paths.get(fullPath);

                    try {
                        return Optional.of(Files.readAllBytes(path));
                    } catch (IOException e) {
                        return Optional.empty();
                    }
                }
        );
    }

    private void writeFile(String fileName, char[] requestBody) {
        if (args.directory().isPresent()) {
            String fullPath = args.directory().get() + fileName;
            Path path = Paths.get(fullPath);

            try {
                String content = new String(requestBody);
                Files.writeString(path, content);
            } catch (IOException e) {
                throw new RuntimeException("Error while writing the file");
            }
        } else {
            throw new RuntimeException("Directory to write the file to was not defined");
        }
    }
}
