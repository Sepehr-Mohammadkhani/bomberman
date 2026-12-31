package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.Utilities.Point;

import java.util.Scanner;

public class ChangeBomb extends PowerUp {
    public ChangeBomb(int playerId, Point location, boolean increase){
        super(playerId, location , increase ? 1 : -1);
    }

    public ChangeBomb(Scanner scanner){
        super(scanner);
    }

    public void doAction(){
        System.out.println(constant);
        gameBoard.getPlayerById(playerId).addBombLimit( constant);
    }

    public String getCode(){
        return "1";
    }
}
