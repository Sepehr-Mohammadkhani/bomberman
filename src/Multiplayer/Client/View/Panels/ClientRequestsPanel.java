package Multiplayer.Client.View.Panels;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.Utilities.Point;
import Multiplayer.Client.ClientGameBoard;
import Multiplayer.Client.ClientThread;
import Multiplayer.Client.View.ClientFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Set;

public class ClientRequestsPanel extends JPanel {
    private ClientThread clientThread;
    private JPanel newGamePanel = null;
    private JButton startNewGameButton = new JButton("Start The Game");
    private JPanel joinPanel = null;
    private JButton joinGameAsPlayer = new JButton("Join The Game");
    private JButton spectate = new JButton("Spectate");
    private JButton getGames = new JButton("Show Games");
    private JList<String> availableGames;
    private String gameName;
    private ClientFrame clientFrame;

    public ClientRequestsPanel(ClientThread clientThread , ClientFrame clientFrame){
        this.clientThread = clientThread;
        this.clientFrame = clientFrame;
        this.setLayout(new BorderLayout());

        JPanel howToStartGame = new JPanel();
        howToStartGame.setLayout(new BoxLayout(howToStartGame , BoxLayout.PAGE_AXIS));
        JButton newGame = new JButton("New Game");
        newGame.addActionListener(actionEvent -> {
                if( newGamePanel == null){

                    newGamePanel = new JPanel();
                    newGamePanel.setLayout(new GridLayout(4,4));

                    JLabel gameName = new JLabel("Game Board Name");
                    newGamePanel.add(gameName);
                    JTextField gameNameField = new JTextField();
                    newGamePanel.add(gameNameField);
                    JLabel x = new JLabel("Game Board Width:");
                    newGamePanel.add(x);
                    JTextField xField = new JTextField();
                    newGamePanel.add(xField);
                    JLabel y = new JLabel("Game Board Height:");
                    newGamePanel.add(y);
                    JTextField yField = new JTextField();
                    newGamePanel.add(yField);
                    JLabel maxPlayers = new JLabel("Maximum Number of Players:");
                    newGamePanel.add(maxPlayers);
                    JTextField maxField = new JTextField();
                    newGamePanel.add(maxField);


                    startNewGameButton.addActionListener(actionEvent1 -> {
                         //start game
                        if(Integer.parseInt(xField.getText()) < 5 || Integer.parseInt(yField.getText()) <5){
                            JOptionPane.showMessageDialog(newGamePanel , "Game board width and height must be greater than 4" , "Game Creating Error" , JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        if(Integer.parseInt(xField.getText()) > 1000 || Integer.parseInt(yField.getText()) > 1000){
                            JOptionPane.showMessageDialog(newGamePanel , "Be realistic :/ \nGame board width and height must be less than 1000" , "Game Creating Error" , JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        if(Integer.parseInt(maxField.getText()) < 1){
                            JOptionPane.showMessageDialog(newGamePanel , "At least one player is needed for playing the game :/" , "Game Creating Error" , JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                            String s = "newGame"+ '\n' + xField.getText() + " " + yField.getText() + '\n' + maxField.getText();
                            PrintStream printer = clientThread.getPrinter();
                            printer.println(s);
                            printer.flush();
                            printer.println(gameNameField.getText());
                            printer.println();
                            printer.flush();

                            this.newGameAndPanel(new Point(Integer.parseInt(xField.getText()), Integer.parseInt(yField.getText())) , 0);
                    });
                }

                ClientRequestsPanel.this.remove(howToStartGame);
                ClientRequestsPanel.this.add(newGamePanel , BorderLayout.CENTER);
                ClientRequestsPanel.this.add(startNewGameButton, BorderLayout.SOUTH);
                ClientRequestsPanel.this.revalidate();

        });
        howToStartGame.add(newGame);
        JButton joinGame = new JButton("Join");
        joinGame.addActionListener(actionEvent -> {
                // join panel
                if(joinPanel == null){
                    joinPanel = new JPanel(new GridBagLayout());
                    GridBagConstraints c1 = new GridBagConstraints();

                    PrintStream printer = clientThread.getPrinter();
                    Scanner scanner = clientThread.getScanner();

                    //String[] names = this.getGames(printer , scanner);

                    //availableGames = new JList<>(names);
                    JScrollPane availableGamesScrollable = new JScrollPane();
                    c1.gridx = 0;
                    c1.gridy = 0;
                    c1.gridwidth = 3;
                    c1.gridheight = 2;
                    //joinPanel.add(availableGamesScrollable , c1);

                    joinGameAsPlayer.addActionListener(actionEvent1 -> {
                            //printer.println("joinGame");
                        String s = "joinGame" + '\n' + gameName;
                        printer.println(s);
                        printer.flush();
                        //ClientGameBoard clientGameBoard = new ClientGameBoard(scanner.n)
//                        printer.println();
//                        printer.flush();
                        int gameBoardCode = scanner.nextInt();
                        this.newGameAndPanel(new Point(scanner) , gameBoardCode);
                    });
                    GridBagConstraints c = new GridBagConstraints();
                    c.gridx = 0;
                    c.gridy = 2;
                    c.gridwidth = 1;
                    c.gridheight = 1;
                    joinPanel.add(joinGameAsPlayer , c);

                    spectate.addActionListener(actionEvent1 -> {
                            // spectate
                    });
                    c.gridx = 1;
                    c.gridy = 2;
                    c.gridwidth = 1;
                    c.gridheight = 1;
                    //c.anchor = GridBagConstraints.EAST;
                    joinPanel.add(spectate , c);

                    getGames.addActionListener(actionEvent1 -> {
                        joinPanel.remove(availableGamesScrollable);
                        availableGames = new JList<>(getGames(printer , scanner));
                        availableGames.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                        availableGames.addListSelectionListener(selectionEvent ->{
                            if(!selectionEvent.getValueIsAdjusting()){
                                gameName = availableGames.getSelectedValue();
                            }
                        });
                        joinPanel.add(new JScrollPane(availableGames) , c1);
                        revalidate();
                    });
                    c.gridx = 2;
                    c.gridy = 2;
                    c.gridwidth = 1;
                    c.gridheight = 1;
                    joinPanel.add(getGames , c);


                }

                ClientRequestsPanel.this.remove(howToStartGame);
                ClientRequestsPanel.this.add(joinPanel);
                ClientRequestsPanel.this.revalidate();

        });
        howToStartGame.add(joinGame);
        this.add(howToStartGame);


    }

    private void newGameAndPanel(Point dimensions , int ownerCode){
        ClientGameBoard gameBoard = new ClientGameBoard(dimensions , clientThread.getPrinter() , clientThread.getScanner() , ownerCode);
        clientThread.setGameBoard(gameBoard);
        ClientGamePanel gamePanel = new ClientGamePanel(gameBoard , ownerCode);
        JFrame frame = new JFrame();
        frame.setBounds(0, 0, Math.min(Toolkit.getDefaultToolkit().getScreenSize().width
                , dimensions.getX()) + GameCell.getDimension() / 2 - 10
                , Math.min(Toolkit.getDefaultToolkit().getScreenSize().height
                        , dimensions.getY()) + GameCell.getDimension() / 2);

        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                gamePanel.leaveGame();


                // hello there


                System.exit(0);
            }
        });
        frame.add(gamePanel, BorderLayout.CENTER);
        frame.setSize(dimensions.getX() * GameCell.getDimension() , dimensions.getY() * GameCell.getDimension());
        frame.setVisible(true);
        clientFrame.setVisible(false);

    }

    private String[] getGames(PrintStream printer , Scanner scanner){


        String s = "getGames";
        printer.println(s);
        printer.flush();
            try{
                Thread.sleep(20);
            }catch (InterruptedException e){
                e.printStackTrace();
            }
        scanner.nextLine();
        int k = scanner.nextInt();
        String[] names = new String[k];
        for(int i = 0 ; i < k ; i++){
            names[i] = scanner.next();
        }

        return names;
    }


}
