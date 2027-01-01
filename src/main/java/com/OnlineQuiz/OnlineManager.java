package com.OnlineQuiz;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class OnlineManager {
    HashMap<Integer, HashMap<String, HashMap<String, String[]>>> quizMap;
    String socketType;
    ServerSocket socket;
    DatagramSocket dsocket;
    ArrayList<Socket> tcpClients;
    int currentQuestion = 1;
    int currentQuiz = 1;
    public record ServerDetails (String addr, int port) {}
    public void connectToQuiz (FileManager fm) {
        this.quizMap = fm.Quizzes;
    }
    public void selectQuiz (int quizNo) {
        this.currentQuiz = quizNo;
    }
    public ServerDetails createSocket (int port) throws IOException, IllegalArgumentException {
        if (port < 0) {
            throw new IllegalArgumentException("Port cannot be less than 0!");
        }
        ServerSocket socket = new ServerSocket(port);
        this.socket = socket;
        this.socketType = "TCP";
        this.dsocket = null;
        ServerDetails sd = new ServerDetails(socket.getInetAddress().getHostAddress(), socket.getLocalPort());
        return sd;

    }
    public ServerDetails createSocket (String protocol, int port) throws IOException, IllegalArgumentException {
        if (protocol.equals("TCP") || protocol.equals("tcp")) {
            ServerSocket socket = new ServerSocket(port);
            this.socket = socket;
            this.socketType = "TCP";
            this.dsocket = null;
            ServerDetails sd = new ServerDetails(socket.getInetAddress().getHostAddress(), socket.getLocalPort());
            return sd;
        } else if (protocol.equals("UDP") || protocol.equals("udp")) {
            DatagramSocket socket = new DatagramSocket(port);
            this.dsocket = socket;
            this.socketType = "UDP";
            this.socket = null;
            ServerDetails sd = new ServerDetails(socket.getLocalAddress().getHostAddress(), socket.getLocalPort());
            return sd;
        }
        else {
            throw new IllegalArgumentException("Port cannot be null!\nUse 0 for automatic selection!");
        }
    }
    public int acceptClients (Integer maxClients, AtomicBoolean event) throws IOException {
        try {
            Thread t = new Thread(() -> acceptTcpClients(maxClients));
            t.start();
            while (!event.get()) {}
            t.interrupt();
            return this.tcpClients.size();
        } catch (IOException e) {
            throw new IOException(e);
        }
    }
    private void acceptTcpClients (Integer maxClients) throws IOException {
        if (maxClients == null) {
            maxClients = 1000;
        }
        else {
            while (this.tcpClients.size() < maxClients) {
                Socket client = this.socket.accept();
                this.tcpClients.add(client);
            }
        }
    }
    public int triggerNextQuestion (Charset encoding) {
        int failed = 0;
        if (socketType.equals("TCP")) {
            Iterator<Socket> it = this.tcpClients.iterator();
            String currentQuiz = Integer.toString(this.currentQuiz);
            String currentQuestion = Integer.toString(this.currentQuestion);
            String[] questionTitleArray = this.quizMap.get(currentQuiz).get(currentQuestion).get("Question");
            String questionTitle = questionTitleArray[0];
            while (it.hasNext()) {
                try {
                    Socket client = it.next();
                    OutputStream out = client.getOutputStream();
                    out.write(questionTitle.getBytes(encoding));
                    out.flush();
                } catch (IOException e) {
                    failed++;
                }
            }
        } else if (socketType.equals("UDP")) {

        }
        return failed;
    }
}
