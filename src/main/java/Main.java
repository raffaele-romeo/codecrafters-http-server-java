import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");

        var port = 4221;
        var requestParser = new RequestParser();
        var requestHandler = new RequestHandler(requestParser);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            try (Socket clientSocket = serverSocket.accept(); // Wait for connection from client.
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(clientSocket.getInputStream()));
                 BufferedWriter out = new BufferedWriter(
                         new OutputStreamWriter(clientSocket.getOutputStream()));
            ) {
                System.out.println("accepted new connection");

                String requestLine = in.readLine();
                if (requestLine == null) {
                    // Handle closed connection
                    return;
                }
                RequestParser.ParsedRequestLine parsedRequestLine = requestParser.parseRequestLine(requestLine);

                var header = in.readLine();
                var parsedHeaders = new ArrayList<RequestParser.Header>();

                while (header != null && !header.isBlank()) {
                    var parsedHeader = requestParser.parseHeader(header);

                    parsedHeaders.add(parsedHeader);

                    header = in.readLine();
                }

                var response = requestHandler.handle(parsedRequestLine, parsedHeaders);

                out.write(response);
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }
}
