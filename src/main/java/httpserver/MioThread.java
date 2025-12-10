package httpserver;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class MioThread extends Thread {
    Socket s;

    public MioThread(Socket s) {
        this.s = s;
    }

    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            DataOutputStream outBinary = new DataOutputStream(s.getOutputStream());

            String firstLine = in.readLine();
            System.out.println("------");
            System.out.println("prima riga:" + firstLine);
            System.out.println("------");
            String[] a = firstLine.split(" ");
            String method = a[0];
            String path = a[1];
            String version = a[2];
            String h;
            int  contentLength = 0;

            do {
                h = in.readLine();
                System.out.println(h);

                if (h.contains("Content-Lenght")) {
                  String[] cont = h.split(" ");
                  try {
                    contentLength = Integer.parseInt(cont[1]);
                  } catch (NumberFormatException e) {

                  } 
                }

            } while (!h.isEmpty() && h != null);

            System.out.println("la richiesta è terminata, ora rispondo!");

            if (!method.equals("GET") || !method.equals("POST") || !method.equals("HEAD")  || firstLine.isEmpty() ) {
                String response = "Bad Request";
                out.println("HTTP/1.1 400 Bad Request");
                out.println("Content-Type: text/html");
                out.println("Content-Length: " + response.length());
                out.println("Server: CasteServer");
                out.println("");
                out.println(response);
                s.close();

            } else {
                if (path.endsWith("/")) {
                    path = path + "index.html";
                }



                File file = new File("Progetto_Castelli" + path);

                if (file.exists()) {
                    out.println("HTTP/1.1 200 OK");
                    out.println("Content-Length: " + file.length() + "");
                    out.println("Content-Type: " + getContentType(file) + "");
                    out.println("");
                    InputStream input = new FileInputStream(file);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = input.read(buf)) != -1) {
                        outBinary.write(buf, 0, n);
                    }
                    input.close();
                } else {
                    String response = "PAGE NON FOUND";
                    out.println("HTTP/1.1 404 NOT FOUND");
                    out.println("Content-Type: text/html");
                    out.println("Content-Length: " + response.length());
                    out.println("Server: CasteServer");
                    out.println("");
                    out.println(response);
                }
            }

        } catch (Exception e) {
        }
    }

    private static String getContentType(File f) {
        String nomeFile = f.getName();
        int dotIndex = nomeFile.lastIndexOf('.');
        if (dotIndex > 0) {

            String extension = nomeFile.substring(dotIndex + 1).toLowerCase();

            switch (extension) {
                case "html":
                    return "text/html";
                case "css":
                    return "text/css";
                case "js":
                    return "application/js";
                case "txt":
                    return "text/html";
                case "jpg":
                    return "image/jpg";
                case "jpeg":
                    return "image/jpeg";
                case "png":
                    return "image/png";
                case "doc":
                    return "text/text";
                case "docx":
                    return "text/text";
            }
        }
        return null;
    }
}