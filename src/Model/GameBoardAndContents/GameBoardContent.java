package Model.GameBoardAndContents;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.Utilities.Point;
import Model.Utilities.Serializable;

import java.util.Scanner;

public abstract class GameBoardContent implements Serializable {
    protected static GameBoard gameBoard;
    protected Point location;

    public GameBoardContent(Point location){
        this.location = location;
    }

    public Point getLocation(){
        return location;
    }

    public static void setGameBoard(GameBoard gameBoard1){
        gameBoard = gameBoard1;
    }

    public int getX() {
        return location.getX();
    }
    public int getY(){
        return location.getY();
    }

    public void setX(int x){location.setX(x);}
    public void setY(int y){location.setY(y);}

    protected GameCell getCellByObjectLocation(int x , int y){
        return getCellByObjectLocation(new Point(x, y));
    }
    protected GameCell getCellByObjectLocation(Point location){
        int x = location.getX() / GameCell.getDimension(), y = location.getY() / GameCell.getDimension();
        return gameBoard.getCell(x, y);
    }

}
