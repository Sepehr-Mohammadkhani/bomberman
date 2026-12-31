package View;

import Model.GameBoardAndContents.GameBoard;

import java.awt.event.KeyEvent;

public class PlayerActionListener {

    public static void setDirectionTrue(KeyEvent e ,GameBoard gameBoard , int i){
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                gameBoard.getPlayers().get(i).setMu(true);
                break;
            case KeyEvent.VK_DOWN:
                gameBoard.getPlayers().get(i).setMd(true);
                break;
            case KeyEvent.VK_LEFT:
                gameBoard.getPlayers().get(i).setMl(true);
                break;
            case KeyEvent.VK_RIGHT:
                gameBoard.getPlayers().get(i).setMr(true);
                break;
        }
    }

    public static void setDirectionFalse(KeyEvent e , GameBoard gameBoard , int i){
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                gameBoard.getPlayers().get(i).setMu(false);
                break;
            case KeyEvent.VK_DOWN:
                gameBoard.getPlayers().get(i).setMd(false);
                break;
            case KeyEvent.VK_LEFT:
                gameBoard.getPlayers().get(i).setMl(false);
                break;
            case KeyEvent.VK_RIGHT:
                gameBoard.getPlayers().get(i).setMr(false);
                break;
        }

    }



}
