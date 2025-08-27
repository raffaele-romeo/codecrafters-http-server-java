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

    public String handle(RequestParser.HttpRequest httpRequest) {
        var path = httpRequest.requestLine().path();

        var response = switch (path) {
            case "/" -> new HttpResponse(StatusCode.OK, "", ContentType.TEXT_PLAIN);
            case String s when s.startsWith("/echo/") -> {
                String echoString = s.substring("/echo/".length());
                yield new HttpResponse(StatusCode.OK, echoString, ContentType.TEXT_PLAIN);
            }
            case "/user-agent" -> {
                var responseBody = httpRequest.headers().getOrDefault("User-Agent", "");
                yield new HttpResponse(StatusCode.OK, responseBody, ContentType.TEXT_PLAIN);
            }
            case String s when s.startsWith("/files/") -> {
                String fileName = s.substring("/files/".length());

                var responseBody = readFile(fileName);

                if (responseBody.isPresent()) {
                    yield new HttpResponse(StatusCode.OK, responseBody.get(), ContentType.OCTET_STREAM);
                } else {
                    yield new HttpResponse(StatusCode.NOT_FOUND, "", ContentType.TEXT_PLAIN);
                }

            }
            default -> new HttpResponse(StatusCode.NOT_FOUND, "", ContentType.TEXT_PLAIN);
        };

        return response.make();
    }

    private Optional<String> readFile(String fileName) {
        return args.directory().flatMap(directory -> {
                    String fullPath = directory + fileName;
                    Path path = Paths.get(fullPath);

                    try {
                        return Optional.of(Files.readString(path));
                    } catch (IOException e) {
                        return Optional.empty();
                    }
                }
        );
    }
}
