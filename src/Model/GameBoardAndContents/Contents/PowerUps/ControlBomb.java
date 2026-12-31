package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.Utilities.Point;

import java.util.Scanner;

public class ControlBomb extends PowerUp {
    public ControlBomb(int playerId , Point location){
        super(playerId, location , 0);
    }

    public ControlBomb(Scanner scanner){
        super(scanner);
    }

    public void doAction(){
        gameBoard.getPlayerById(playerId).setBombControl(true);
    }

    public String getCode(){
        return "5";
    }
}
