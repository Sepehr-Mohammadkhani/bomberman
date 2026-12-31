package Model.GameBoardAndContents.Contents.MovingObjects.Creature;

import Model.Utilities.Point;

public class ReflectionTest extends Creature {

    public ReflectionTest(Point point){
        super(point , 25);
    }

    protected int getSpeed(){
        return 23;
    }

    public int getEntryLevel(){
        return 5;
    }

    public int getLevel(){
        return 5;
    }

    public void step(){}
}
