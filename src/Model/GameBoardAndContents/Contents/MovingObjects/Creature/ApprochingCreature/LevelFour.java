package Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature;

import Model.Utilities.Point;

import java.util.Scanner;

public class LevelFour extends ApproachingCreature {

    private int movingSpeed = cellDimension / 50;

    public LevelFour(Point location) {
        super(location, 50);
        isGhost = true;
        chooseDirectionRandomly(1, 1, 1, 1);
    }

    protected int getSpeed(){
        return this.movingSpeed;
    }

    public int getEntryLevel(){
        return 4;
    }


    public LevelFour(Scanner scanner){
        super(new Point(scanner) , 50);
        super.load(scanner);
        isGhost = true;
    }

    public int getLevel() {
        return 4;
    }

}