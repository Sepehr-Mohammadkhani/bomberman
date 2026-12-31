package Model.GameBoardAndContents.Contents.PowerUps;

import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.GameBoardAndContents.GameBoardContent;
import Model.Utilities.Point;

import java.awt.*;
import java.io.PrintStream;
import java.util.Scanner;

public abstract class PowerUp extends GameBoardContent {
    protected int playerId;
    protected int constant;

    public PowerUp(int playerId, Point location , int constant){
        super(location);
        this.playerId = playerId;
        this.constant = constant;
    }

    public PowerUp(Scanner scanner){
        super(new Point(scanner));
        load(scanner);
    }

    public abstract void doAction();

    protected abstract String getCode();

    public void load(Scanner scanner){
        this.playerId = scanner.nextInt();
        this.constant = scanner.nextInt();
    }
    public void save(PrintStream printer){
        printer.println("PowerUp" + '\n' + getCode());
        location.save(printer);
        printer.println(playerId);
        printer.println(constant);
        printer.println(gameBoard.isPowerUpFound(this));
    }
}
