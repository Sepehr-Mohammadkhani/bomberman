package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.Utilities.Point;

import java.util.Scanner;

public class Ghost extends PowerUp {
    public Ghost(int playerId , Point location){
        super(playerId, location , 0);
    }

    public Ghost(Scanner scanner){
        super(scanner);
    }

    public void doAction(){
        gameBoard.getPlayerById(playerId).setGhost(true);
    }

    public String getCode(){
        return "6";
    }
}
