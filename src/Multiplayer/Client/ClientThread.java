package Multiplayer.Client;

import Model.GameBoardAndContents.GameBoard;
import Multiplayer.Server.ServerGameBoard;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;

public class ClientThread extends Thread {
    private ClientGameBoard gameBoard = null;
    private boolean isPlaying = true;

    private Socket clientSocket = null;
    private BufferedInputStream inputStream;
    private BufferedOutputStream outputStream;
    private PrintStream printer;
    private Scanner scanner;

    public ClientThread (String ip , int port){
        try {
            clientSocket = new Socket(ip, port);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public boolean isConnected(){
        return clientSocket != null;
    }

    public void setGameBoard(ClientGameBoard gameBoard){
        this.gameBoard = gameBoard;
    }

//    public void startGame(int x, int y , int maxPlayers){
//        printer.println("newGame");
//        printer.print(x + " " + y + '\n' + maxPlayers);
//        printer.flush();
//    }

    public void run(){
        try{
            outputStream = new BufferedOutputStream(clientSocket.getOutputStream());
            inputStream = new BufferedInputStream(clientSocket.getInputStream());
            printer = new PrintStream(outputStream);
//            printer.write(12);
//            printer.flush();
            scanner = new Scanner(inputStream);
        }catch(IOException e){
            e.printStackTrace();
        }

        while (!isInterrupted() && clientSocket.isConnected()) {
            try{
                Thread.sleep(20);
            }catch(InterruptedException e){
                e.printStackTrace();
            }
            if (gameBoard != null && isPlaying) {
                gameBoard.sendClientActions();
                gameBoard.receivePacket();
            }

        }
        try{
            clientSocket.close();
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public PrintStream getPrinter(){
        return printer;
    }

    public Scanner getScanner(){
        return scanner;
    }


}
