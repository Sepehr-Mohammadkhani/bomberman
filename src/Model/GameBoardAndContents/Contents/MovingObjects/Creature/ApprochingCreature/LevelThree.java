package Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature;

import Model.Utilities.Point;

import java.util.Scanner;

public class LevelThree extends ApproachingCreature {

    private int movingSpeed = cellDimension / 25;

    public LevelThree(Point location){
        super(location , 25);
        chooseDirectionRandomly(1,1,1,1);
    }

    protected int getSpeed(){
        return this.movingSpeed;
    }

    public int getEntryLevel(){
        return 3;
    }


    public LevelThree(Scanner scanner){
        super(new Point(scanner) , 25);
        super.load(scanner);
    }

    public int getLevel(){
        return 3;
    }
}
