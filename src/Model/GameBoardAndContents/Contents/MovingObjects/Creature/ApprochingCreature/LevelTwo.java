package Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature;

import Model.Utilities.Point;

import java.util.Scanner;

public class LevelTwo extends ApproachingCreature {

    private int movingSpeed = cellDimension / 50;

    public LevelTwo (Point location){
        super(location ,50);
        chooseDirectionRandomly(1,1,1,1);
    }

    public int getEntryLevel(){
        return 2;
    }

    public int getSpeed(){
        return movingSpeed;
    }

    public LevelTwo(Scanner scanner){
        super(new Point(scanner) , 50);
        super.load(scanner);
    }

    public int getLevel(){
        return 2;
    }
}
