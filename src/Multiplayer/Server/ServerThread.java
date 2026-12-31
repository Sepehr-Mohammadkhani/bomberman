package Multiplayer.Server;

import Model.Utilities.Point;

import java.io.*;
import java.net.Socket;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Scanner;
import java.util.Set;

public class ServerThread extends Thread {
    private ServerGameBoard gameBoard = null;

    private Socket clientSocket;
    private BufferedOutputStream outputStream = null;
    private BufferedInputStream inputStream = null;
    private Scanner scanner = null;
    private PrintStream printer = null;

    public ServerThread(Socket clientSocket){
        this.clientSocket = clientSocket;
    }


    public void run(){
        try {
            outputStream = new BufferedOutputStream(clientSocket.getOutputStream());
            inputStream = new BufferedInputStream(clientSocket.getInputStream());
            printer = new PrintStream(outputStream);
            // if 250 is first byte in client socket input stream, means a game server is available with that ip and port
            outputStream.write(250);
            outputStream.flush();
            scanner = new Scanner(inputStream);

        }catch (IOException e){
            e.printStackTrace();
        }

        while (!isInterrupted() && clientSocket.isConnected()){
            if(gameBoard != null){
                try{
                    Thread.sleep(20);
                }catch(InterruptedException e){
                    e.printStackTrace();
                }
                gameBoard.step();

                gameBoard.sendChanges();
                gameBoard.ClientActionListener();
            }
            else if(scanner.hasNext()) {
                String next = scanner.next();
                if (next.equals("newGame")) {
                    System.out.println("hell");
                    Point dim = new Point(scanner);
                    int max = scanner.nextInt();
                    scanner.nextLine();
                    String name = scanner.nextLine();
                    System.out.println(dim.getX() + " , " + dim.getY() + " : " + max + " " + name);
                    gameBoard = new ServerGameBoard(dim, max, printer, scanner);
                    ListenerThread.putGameBoard(gameBoard, name);
                }

                else if(next.equals("getGames")){
                    Set<String> names = ListenerThread.getGameBoardsNames();
                    System.out.println("getGames");
                    printer.println();
                    printer.println(names.size());
                    for(String name : names){
                        printer.println(name);
                    }
                    printer.flush();
                }

                else if (next.equals("joinGame")) {
                    System.out.println("wanna join game");
                    if(ListenerThread.addClientToGameBoard(scanner.next() , printer, scanner)) {
//                        printer.println("joined");
//                        printer.flush();
                        return;
                    }
                    else{
                        printer.println("couldn't join");
                        printer.flush();
                    }
                }
            }

        }

        try{
            clientSocket.close();
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    public static void addCreature(URL url , String className){
        URLClassLoader classLoader = new URLClassLoader(new URL[]{url});
        try {
            System.out.println("***" + url.toString() + '\n' + className);
            ServerGameBoard.addCreature(classLoader.loadClass(className));
            //classLoader.loadClass(className);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

    }
}
