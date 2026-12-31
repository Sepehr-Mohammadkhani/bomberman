package Model.GameBoardAndContents;

import Model.Utilities.Point;

import java.util.Scanner;

public abstract class ChangingContent extends GameBoardContent {
    public ChangingContent(Point location){
        super(location);
    }

    public abstract void doActions(Scanner scanner);

}
