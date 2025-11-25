package ahnx.scuola;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws IOException {
        final int port = 3000;
        try (ServerSocket server = new ServerSocket(port)) {

            while (true) {
                Socket accepted = server.accept();

                ClientHandler client = new ClientHandler(accepted);

                String request = client.readMessage();
                System.out.println(request);
                String header = "";
                do {
                    header = client.readMessage();
                    System.out.println(header);
                } while (!header.isEmpty());

                int status = validateRequest(request);

                String response = "";

                switch (status) {
                    case 200:
                        response = "ciao hai raggiunto il sito";
                        client.sendMessage("HTTP/1.1 200 OK");
                        client.sendMessage("Content-Length: " + response.length());
                        client.sendMessage("Content-Type: text/plain");
                        client.sendMessage("");
                        client.sendMessage(response);

                        break;

                    case 301:
                        client.sendMessage("HTTP/1.1 301 Moved Permanently");
                        client.sendMessage("Location: /ciao.html");
                        client.sendMessage("");
                        break;

                    default:
                        response = "<html>\r\n" + //
                                "<head><title>404 Not Found</title></head>\r\n" + //
                                "<body>\r\n" + //
                                "<center><h1>404 Not Found</h1></center>\r\n" + //
                                "<hr><center>nginx</center>\r\n" + //
                                "</body>\r\n" + //
                                "</html>\r\n" + //
                                "<!-- a padding to disable MSIE and Chrome friendly error page -->\r\n" + //
                                "<!-- a padding to disable MSIE and Chrome friendly error page -->\r\n" + //
                                "<!-- a padding to disable MSIE and Chrome friendly error page -->\r\n" + //
                                "<!-- a padding to disable MSIE and Chrome friendly error page -->\r\n" + //
                                "<!-- a padding to disable MSIE and Chrome friendly error page -->\r\n" + //
                                "<!-- a padding to disable MSIE and Chrome friendly error page -->\r\n" + //
                                "";
                        client.sendMessage("HTTP/1.1 404 NOT FOUND");
                        client.sendMessage("Content-Length: " + response.length());
                        client.sendMessage("Content-Type: text/html");
                        client.sendMessage("");
                        client.sendMessage(response);
                        break;
                }

                String contentType = "text/plain";

                client.sendMessage(response);
            }

        }

    }

    public static int validateRequest(String request) {
        if (request.equals("GET /ciao.html HTTP/1.1")) {
            return 200;
        }
        if (request.equals("GET /ciao HTTP/1.1")) {
            return 301;
        }
        return 404;
    }

    /*
     * public static String createResponse(String body)[
     * client.sendMessage("HTTP/1.1 404 NOT FOUND");
     * client.sendMessage("Content-Length: " + body.length());
     * client.sendMessage("Content-Type: text/html");
     * client.sendMessage("");
     * client.sendMessage(body);
     * ]
     */

}