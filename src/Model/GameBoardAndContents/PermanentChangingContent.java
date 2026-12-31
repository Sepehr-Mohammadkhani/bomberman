package Model.GameBoardAndContents;

import Model.Utilities.Point;

public abstract class PermanentChangingContent extends ChangingContent {
    public PermanentChangingContent(Point location){
        super(location);
    }
    public abstract void step();
}
