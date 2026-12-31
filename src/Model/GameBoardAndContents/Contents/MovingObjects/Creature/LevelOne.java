package Model.GameBoardAndContents.Contents.MovingObjects.Creature;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;

import java.io.PrintStream;
import java.util.Scanner;

public class LevelOne extends Creature {

    private int movingSpeed = cellDimension / 50;
    
    public LevelOne(Point location){
        super( location,  50);
        chooseDirectionRandomly(1,1,1,1);

    }

    public int getEntryLevel(){
        return 1;
    }

    public LevelOne(Scanner scanner){
        super(new Point(scanner), 50);
        super.load(scanner);
    }

    protected int getSpeed(){
        return this.movingSpeed;
    }
    
    public int getLevel(){
        return 1;
    }

    public void step(){

        if(!this.move()) {
            chooseDirWithOppositesChance(1);
        }
        if(++numberOfSteps == 1000){
            numberOfSteps = 0;
            chooseDirWithDirChance(1);

        }

    }


}
