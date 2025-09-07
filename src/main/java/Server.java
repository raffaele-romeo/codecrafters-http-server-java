import model.HeaderKeys;
import parser.RequestParser;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private final int port;
    private final Router router;
    private final HttpResponseProcessor httpResponseProcessor;

    public Server(int port, Router router, HttpResponseProcessor httpResponseProcessor) {
        this.port = port;
        this.router = router;
        this.httpResponseProcessor = httpResponseProcessor;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Accepted new connection");
                Thread.ofVirtual().start(() -> handleClient(clientSocket));
            }
        }
    }

    private void handleClient(Socket clientSocket) {
        BufferedReader in = null;
        OutputStream out = null;

        try {
            in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream()));
            out = clientSocket.getOutputStream();
            int socketTimeout = 30000; // 30 seconds

            clientSocket.setSoTimeout(socketTimeout);
            var keepAlive = true;

            while (keepAlive) {
                var httpRequest = RequestParser.parseFromSocket(in);

                if (httpRequest == null) {
                    return;
                }

                var httpResponse = router.handle(httpRequest);
                var formattedResponse = httpResponseProcessor.process(httpRequest, httpResponse);
                formattedResponse.writeTo(out);

                keepAlive = httpRequest.getHeader(HeaderKeys.Connection)
                        .map(header -> !header.equals("close"))
                        .orElse(true);
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();

                if (in != null) {
                    in.close();
                }

                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                System.out.println("Exception while closing connection: " + e.getMessage());
            }
        }
    }
}
