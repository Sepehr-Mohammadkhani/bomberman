package SinglePlayer;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;
import SinglePlayer.Frames.GameFrame;
import SinglePlayer.Frames.StartFrame;
import View.PlayerActionListener;
import View.Renderers.GameRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.Serializable;
import java.util.Scanner;

public class GamePanel extends JPanel implements KeyListener, Serializable {
//    private Thread animationThread = null;
//    private Thread stepThread = null;
    private long stepThreadDelay = 15;
    private long animatingThreadDelay = 9;
    private boolean animating = false;

    private FileInputStream loadingFile;

    private GameBoard gameBoard;

    private GameFrame gameFrame;

    private GameRenderer renderer;

    //
    public GamePanel (GameBoard gameBoard, GameFrame gameFrame){
        this.gameFrame = gameFrame;
        this.gameBoard = gameBoard;
        this.renderer = new GameRenderer(gameBoard, gameFrame.getDimensions());
        this.animatingInit();
    }

    private void animatingInit(){
//        if(animationThread != null){
//            animationThread.interrupt();
//        }

         Thread animationThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while(true){
                    try {
                        Thread.sleep(animatingThreadDelay);
                    } catch (InterruptedException e) {
                        System.out.println("Animation thread is interrupted");
                        e.printStackTrace();
                    }
                    if (!getAnimating()) {
                        continue;
                    }
                    repaint();
                }
            }
        });

//        if(stepThread != null){
//            stepThread.interrupt();
//        }

         Thread stepThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while(true){
                    try{
                        Thread.sleep(stepThreadDelay);
                    }catch(InterruptedException e){
                        System.out.println("Step thread is interrupted");
                        e.printStackTrace();
                    }
                    if(!getAnimating()){
                        continue;
                    }
                    gameBoard.step();
                }
            }
        });

        this.setVisible(true);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.setAnimating(true);

        animationThread.start();
        stepThread.start();

    }

    public void setLevel(int level , int points){
        setAnimating(false);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        renderer.setLevel();
        repaint();
        //revalidate();

        JTextArea levelPane = new JTextArea();
        levelPane.setBounds(screenSize.width / 5 , screenSize.height / 5 , screenSize.width / 5 , GameCell.getDimension() / 2);
        levelPane.setFont(new Font(Font.SANS_SERIF , Font.ITALIC, GameCell.getDimension() / 2));
        levelPane.setEditable(false);
        levelPane.setText("LEVEL : " + Integer.toString( level) + '\n' + "POINTS  : " + Integer.toString(points) );
        this.add(levelPane);

        //this.repaint();
        this.revalidate();


        try {
            Thread.sleep(3000);
        }catch (InterruptedException e){
            System.out.println("thread at level start frame is interrupted");
        }

        this.removeAll();
        super.paint(getGraphics());

        setAnimating(true);

    }

    //


    public void gameOver(int level , int points){
        setAnimating(false);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        JTextArea levelPane = new JTextArea();
        levelPane.setBounds(screenSize.width / 5 , screenSize.height / 5 , screenSize.width / 5 , GameCell.getDimension() / 2);
        levelPane.setFont(new Font(Font.SANS_SERIF , Font.ITALIC, GameCell.getDimension() / 2));
        levelPane.setEditable(false);
        levelPane.setText("GAME OVER" + '\n' + "LEVEL : " + Integer.toString( level)+ '\n' + "POINTS : " + Integer.toString(points));
        this.add(levelPane);

        JButton restartButton = new JButton("Restart The Game");
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                StartFrame startFrame = new StartFrame();
                startFrame.setVisible(true);
                gameFrame.setVisible(false);
            }
        });
        this.add(restartButton);
        this.revalidate();


    }

    public void paintComponent(Graphics g){
        synchronized (this) {
            super.paintComponent(g);
            renderer.renderContents(g);
        }
    }

    private boolean getAnimating(){
        synchronized(this){
            return animating;
        }
    }

    private void setAnimating(boolean animating){
        synchronized(this){
            this.animating = animating;
        }
    }

    //
    private void save(PrintStream printer){
            gameBoard.save(printer);
    }

    public void load(Scanner scanner){
        this.setAnimating(false);
        gameBoard.load(scanner);
        renderer = new GameRenderer(gameBoard, gameFrame.getDimensions());
        gameFrame.revalidate();
        this.setAnimating(true);

    }

    //
    public void keyTyped(KeyEvent e){
        if(!getAnimating())
            return;

        if (e.getKeyChar() == 'b') {
            gameBoard.getPlayers().get(0).plantBomb();
        } else if (e.getKeyChar() == 'e') {
            gameBoard.getPlayers().get(0).explodeBombManually();
        }


    }

    public void keyPressed(KeyEvent e){
        if(getAnimating()) {

            PlayerActionListener.setDirectionTrue(e , gameBoard , 0);

            if ((e.getKeyCode() == KeyEvent.VK_S) && ((e.getModifiers() & KeyEvent.CTRL_MASK) != 0)) {
                this.setAnimating(false);

                JFileChooser chooser = new JFileChooser();
                chooser.showOpenDialog(this);
                gameBoard.getPlayers().get(0).stopMoving();
                try (PrintStream printer = new PrintStream(chooser.getSelectedFile())) {
                    this.save(printer);
                } catch (Exception exception) {
                    System.out.println("Exception in saving to file");
                    exception.printStackTrace();
                }
                this.setAnimating(true);
                if(gameBoard.getBombs().size() > 0)
                    System.out.println("bomb delay after save" + gameBoard.getBombs().get(0).getTimeDelay());

            }
            else if ((e.getKeyCode() == KeyEvent.VK_O) && ((e.getModifiers() & KeyEvent.CTRL_MASK) != 0)) {
                this.setAnimating(false);
                JFileChooser chooser = new JFileChooser();
                int result = chooser.showOpenDialog(this);
                gameBoard.getPlayers().get(0).stopMoving();
                if (result == JFileChooser.APPROVE_OPTION) {
                    try (Scanner scanner = new Scanner(chooser.getSelectedFile())) {
                        gameBoard = new GameBoard(new Point(scanner));
                        gameBoard.setPanel(this);
                        this.load(scanner);
                    } catch (FileNotFoundException exception) {
                        System.out.println("Exception in loading from file");
                        exception.printStackTrace();
                    }
                }

                this.setAnimating(true);
                if(gameBoard.getBombs().size() > 0)
                    System.out.println("bomb delay after load" + gameBoard.getBombs().get(0).getTimeDelay());


            }
        }

    }

    public void keyReleased(KeyEvent e) {
        //if(getAnimating()) {
        PlayerActionListener.setDirectionFalse(e , gameBoard , 0);
        //}
    }
}


