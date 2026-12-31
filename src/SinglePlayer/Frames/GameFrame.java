package SinglePlayer.Frames;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;
import SinglePlayer.GamePanel;

import javax.swing.*;
import java.awt.*;
import java.util.Scanner;

public class GameFrame extends JFrame {
    private GameBoard gameBoard;
    private GamePanel gamePanel;
    private Point dimensions = new Point(Toolkit.getDefaultToolkit().getScreenSize().width , Toolkit.getDefaultToolkit().getScreenSize().height);

    public GameFrame(GameBoard gameBoard){
        this.gameBoard = gameBoard;

        this.setBounds(0, 0, Math.min(dimensions.getX(), gameBoard.getMaxWidth()) + GameCell.getDimension() / 2 - 10 , Math.min(dimensions.getY(), gameBoard.getMaxHeight()) + GameCell.getDimension() / 2);

        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        gamePanel = new GamePanel(gameBoard, this);

        gameBoard.setPanel(gamePanel);

        this.add(gamePanel, BorderLayout.CENTER);
        this.setVisible(true);

  }

  public Point getDimensions(){
        return dimensions;
  }

  public void load(Scanner scanner){
        gamePanel.load(scanner);
  }
}
