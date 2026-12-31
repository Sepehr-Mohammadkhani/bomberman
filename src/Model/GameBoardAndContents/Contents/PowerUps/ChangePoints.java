package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.Utilities.Point;

import java.util.Scanner;

public class ChangePoints extends PowerUp {
    public ChangePoints(int playerId, Point location, boolean increase){
        super(playerId, location , increase ? 100 : -100);
    }

    public ChangePoints(Scanner scanner){
        super(scanner);
    }

    public void doAction(){
        System.out.println(constant);
        gameBoard.getPlayerById(playerId).addPoints(constant);
    }

    public String getCode(){
        return "2";
    }

}
