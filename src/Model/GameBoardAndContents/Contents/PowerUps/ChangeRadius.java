package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.Utilities.Point;

import java.util.Scanner;

public class ChangeRadius extends PowerUp {

    public ChangeRadius(int playerId, Point location, boolean increase){
        super(playerId , location , increase ? 1 : -1);
    }

    public ChangeRadius(Scanner scanner){
        super(scanner);
    }

    public void doAction(){
        System.out.println(constant);
        gameBoard.getPlayerById(playerId).addBombRadius(constant);
    }

    public String getCode(){
        return "3";
    }
}
