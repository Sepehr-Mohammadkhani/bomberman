package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.Utilities.Point;

import java.util.Scanner;

public class ChangeSpeed extends PowerUp {

    public ChangeSpeed(int playerId, Point location, boolean increase){
        super(playerId, location , increase ? 1 : -1);
    }

    public ChangeSpeed(Scanner scanner){
        super(scanner);
    }

    public void doAction(){
        System.out.println(constant);
        gameBoard.getPlayerById(playerId).addSpeed(constant);
    }

    public String getCode(){
        return "4";
    }
}
