import parser.ArgsParser;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");
        var port = 4221;

        try {
            var parsedArgs = ArgsParser.parse(args);
            var router = new Router(parsedArgs);
            var responseFormatter = new HttpResponseProcessor();

            new Server(port, router, responseFormatter).start();
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
    }
}
