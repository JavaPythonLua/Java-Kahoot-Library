package com.OnlineQuiz.Client;

import java.io.IOException;
import java.io.InputStream;
import java.net.*;
import java.nio.charset.Charset;
import java.util.Arrays;

public class OnlineManager {
    Socket socket;
    public int connectToQuiz (String protocol, String host, int port, int timeout) throws IOException, UnknownHostException { //TIMEOUT MUST BE IN SECONDS
        if (protocol.equals("TCP")) {
            if (this.socket == null) {
                Socket socket = new Socket();
            } else {
                Socket socket = this.socket;
            }
            socket.connect(new InetSocketAddress(host, port), timeout / 1000);
            if (socket.isConnected()) {
                this.socket = socket;
                return 0;
            } else {
                return 1;
            }
        }
        else {
            return 1;
        }
    }
    public String waitForNextQuestion (Charset encoding) throws IOException{
        InputStream in = socket.getInputStream();
        byte[] buffer = new byte[1024];
        int bytesRead = in.read(buffer);
        if (bytesRead != -1) {
            String question = new String(buffer, 0, bytesRead, encoding);
            return question;
        } else {
            throw new IOException();
        }
    }
}

