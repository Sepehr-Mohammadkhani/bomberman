package Model.GameBoardAndContents.Contents;

import Model.GameBoardAndContents.GameBoardContent;
import Model.Utilities.Point;

import java.io.PrintStream;
import java.util.Scanner;

public class Door extends GameBoardContent {
    public Door(Point location){
        super(location);
    }

    public Door(Scanner scanner){
        super(new Point(scanner));
    }

    public void load(Scanner scanner){}
    public void save(PrintStream printer){
        printer.println("Door");
        location.save(printer);
        printer.println(gameBoard.isDoorFound());
    }
}
