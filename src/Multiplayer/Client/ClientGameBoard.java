package Multiplayer.Client;

import Model.GameBoardAndContents.Contents.Bomb;
import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;
import Multiplayer.Client.View.Panels.ClientGamePanel;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class ClientGameBoard extends GameBoard{
    private PrintStream printer;
    private Scanner scanner;

    private ClientGamePanel clientPanel;
    private boolean gameInProgress = true;
    private int playerCode;
    private StringBuilder outputPacket = new StringBuilder();
    private int numberOfActions = 0;
    private ArrayList<Player> inGamePlayers = new ArrayList<>();

    public ClientGameBoard(Point dimensions , PrintStream printer , Scanner scanner , int code){
        super(dimensions);
        this.printer = printer;
        this.scanner = scanner;
        scanner.nextLine();
        super.load(scanner);
        inGamePlayers.addAll(super.players);
        this.playerCode = code;
        System.out.println("client game board load passed");
    }

    public void setClientGamePanel(ClientGamePanel panel){
        this.clientPanel = panel;
    }

    protected void setLevel(int level){
        //gameInProgress = false;
        super.dimensions = new Point(scanner);
        super.load(scanner);
        try{
            PrintStream printer = new PrintStream(new FileOutputStream("folan.txt"));
            super.save(printer);
        }catch (FileNotFoundException e){
            e.printStackTrace();
        }
        inGamePlayers.clear();
        inGamePlayers.addAll(super.players);
        clientPanel.setLevel();
        System.out.println("set level");
        gameInProgress = true;
    }

    public void leaveGame(){
//        outputPacket.append(-1 + '\n');
//        numberOfActions++;
    }

    public ArrayList<Player> getPlayers(){
        return inGamePlayers;
    }

    public void addPlayerActions(String action){
        outputPacket.append(action + '\n');
        numberOfActions++;
    }

    public void sendClientActions(){
        if(gameInProgress) {
            printer.println(numberOfActions);
            printer.println(outputPacket);
            printer.flush();
            outputPacket.setLength(0);
            numberOfActions = 0;
        }
    }

    public void receivePacket(){
            if (gameInProgress) {
                String g = scanner.next();
                int numberOfChangedContents = Integer.parseInt(g);
                for (int j = 0; j < numberOfChangedContents; j++) {
                    String s = scanner.nextLine();

                    if (s.equals("Creature")) {
                        int code = scanner.nextInt();

                        switch (scanner.nextInt()) {
                            case 0:
                                creatures.get(code).permanentChange(scanner);
                                break;
                            case 1:
                                int l = scanner.nextInt();
                                for (int k = 0; k < l; k++) {
                                    creatures.get(code).doActions(scanner);
                                }
                                break;
                            case 2:
                                creatures.remove(code);
                                break;
                        }
                    } else if (s.equals("Player")) {
                        int code = scanner.nextInt();
                        switch (scanner.nextInt()) {
                            case 0:
                                inGamePlayers.get(code).permanentChange(scanner);
                                break;
                            case 1:
                                int l = scanner.nextInt();
                                for (int k = 0; k < l; k++) {
                                    inGamePlayers.get(code).doActions(scanner);
                                }
                                break;
                            case 2:
                                inGamePlayers.get(code).setInGame(false);
                                inGamePlayers.remove(code);
                                break;
                            case 3:
                                Player player = new Player(code);
                                players.add(player);
                                inGamePlayers.add(player);
                                break;
                            case 4 :
                                inGamePlayers.remove(players.get(code));
                                players.remove(code);
                                System.out.println("removed");
                                break;
                        }
                    } else if (s.equals("Exploding Cell")) {
                        String next = scanner.next();
                        if (next.equals("add")) {
                            super.explodingCells.add(cells[scanner.nextInt()][scanner.nextInt()]);
                        } else if (next.equals("change")) {
                            super.explodingCells.get(scanner.nextInt()).setExploding(scanner.nextBoolean());
                        } else if (next.equals("remove")) {
                            int index = scanner.nextInt();
                            super.explodingCells.get(index).setState(scanner.next());
                            super.explodingCells.get(index).setExploding(false);
                            super.explodingCells.remove(index);
                        }
                    } else if (s.equals("PowerUp")) {
                        String next = scanner.next();
                        if (next.equals("remove")) {
                            super.removePowerUp(super.powerUps.get(scanner.nextInt()));

                        } else if (next.equals("setAvailable")) {
                            super.addAvailablePowerUp(super.powerUps.get(scanner.nextInt()));
                        }
                    } else if (s.equals("Bomb")) {
                        String next = scanner.next();
                        if (next.equals("remove")) {
                            removeChangingContent(bombs.get(scanner.nextInt()));
                        } else if (next.equals("new")) {
                            addContent(new Bomb(scanner));
                        }
                    } else if (s.equals("GameCell")) {
                        cells[scanner.nextInt()][scanner.nextInt()].doActions(scanner);
                    } else if (s.equals("Door")) {
                        setDoorFound();
                    } else if (s.equals("Set Level")) {
                        gameInProgress = false;
                        this.setLevel(scanner.nextInt());
                    } else {
                        j--;
                    }
                }
            }
    }

}
