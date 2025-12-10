package httpserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws Exception {
        
        ServerSocket ss = new ServerSocket(8080);
        while (true) {
            Socket s = ss.accept();
            MioThread t = new MioThread(s);
            t.start();
            
        }
        
    }
}