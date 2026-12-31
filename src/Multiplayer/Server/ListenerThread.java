package Multiplayer.Server;

import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;

public class ListenerThread extends Thread {
    private ArrayList<ServerThread> threads;
    private ServerSocket serverSocket = null;
    private int port;

    private static HashMap<String , ServerGameBoard> gameBoards = new HashMap<>();

    public ListenerThread(int port){
        threads = new ArrayList<>();
        this.port = port ;
    }

    public void run(){
        try {
            serverSocket = new ServerSocket(port);
        }catch(IOException e){
            e.printStackTrace();
        }

        while(!isInterrupted() && !serverSocket.isClosed()){
            try{
                Socket clientSocket = serverSocket.accept();
                ServerThread thread = new ServerThread(clientSocket) ;
                threads.add(thread);
                thread.start();
            }catch(IOException e){
                e.printStackTrace();
            }
        }

        for(ServerThread thread : threads){
            thread.interrupt();
        }

        try{
            serverSocket.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    static boolean addClientToGameBoard(String gameName , PrintStream out , Scanner in){
        return gameBoards.get(gameName).addClient(out , in);
    }

    static void putGameBoard(ServerGameBoard gameBoard, String name){
        System.out.println("put game");
        gameBoards.put(name , gameBoard);
        for(String na : gameBoards.keySet()) {
            System.out.println("listnern put" + na);
        }
    }

    static Set<String> getGameBoardsNames(){
        for(String name : gameBoards.keySet()){
            System.out.println("lisner name" + name);
        }
        return gameBoards.keySet();
    }
}
