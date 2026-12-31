package Multiplayer.Client.View.Panels;

import Model.Utilities.Point;
import Multiplayer.Client.ClientGameBoard;
import View.Renderers.GameRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class ClientGamePanel extends JPanel implements KeyListener {
    private boolean animating = false;
    private ClientGameBoard gameBoard;
    private GameRenderer renderer;
    private long animatingThreadDelay = 9;
    //private int playerCode;

    public ClientGamePanel(ClientGameBoard gameBoard , int ownerCode){
        this.gameBoard = gameBoard;
        gameBoard.setClientGamePanel(this);

        this.renderer = new GameRenderer(gameBoard , new Point(Toolkit.getDefaultToolkit().getScreenSize().width , Toolkit.getDefaultToolkit().getScreenSize().height) , ownerCode);

        Thread animationThread = new Thread( ()-> {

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

        });



        this.setVisible(true);
        this.setFocusable(true);
        this.setAnimating(true);
        this.addKeyListener(this);

        animationThread.start();
    }

    public void paintComponent(Graphics g){
        synchronized (this) {
            super.paintComponent(g);
            renderer.renderContents(g);
        }
    }

    public void setLevel(){
        renderer = new GameRenderer(gameBoard , new Point(Toolkit.getDefaultToolkit().getScreenSize().width , Toolkit.getDefaultToolkit().getScreenSize().height));
    }


    private boolean getAnimating(){
        synchronized(this){
            return animating;
        }
    }

    public void setAnimating(boolean animating){
        synchronized(this){
            this.animating = animating;
        }
    }

    public void leaveGame(){
        gameBoard.leaveGame();
    }

    public void keyTyped(KeyEvent e){
        if(getAnimating()){
            if(e.getKeyChar() == 'b'){
                gameBoard.addPlayerActions("9");
            }
            else if(e.getKeyChar() == 'e'){
                gameBoard.addPlayerActions("10");
            }
        }
    }

    public void keyPressed(KeyEvent e) {
        if (getAnimating()) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    gameBoard.addPlayerActions("0 true");
                    break;
                case KeyEvent.VK_DOWN:
                    gameBoard.addPlayerActions("1 true");
                    break;
                case KeyEvent.VK_LEFT:
                    gameBoard.addPlayerActions("2 true");
                    break;
                case KeyEvent.VK_RIGHT:
                    gameBoard.addPlayerActions("3 true");
                    break;
            }

        }
    }

    public void keyReleased(KeyEvent e){

        if (getAnimating()) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    gameBoard.addPlayerActions("0 false");
                    break;
                case KeyEvent.VK_DOWN:
                    gameBoard.addPlayerActions("1 false");
                    break;
                case KeyEvent.VK_LEFT:
                    gameBoard.addPlayerActions("2 false");
                    break;
                case KeyEvent.VK_RIGHT:
                    gameBoard.addPlayerActions("3 false");
                    break;
            }

        }


    }



}
