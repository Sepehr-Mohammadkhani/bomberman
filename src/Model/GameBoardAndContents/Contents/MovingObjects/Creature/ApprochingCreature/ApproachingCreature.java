package Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.Creature;
import Model.Utilities.Point;

abstract class ApproachingCreature extends Creature {
    protected ApproachingCreature(Point location , int cellDimensionToSpeedRatio){
        super(location, cellDimensionToSpeedRatio);
    }

    private void setYDir(int y){
        switch (y){
            case 2: setMd(true);break;
            case -2: setMu(true);break;
        }
    }

    private void setXDir(int x){
        switch(x){
            case 1 : setMr(true);break;
            case -1 : setMl(true);break;
        }
    }

    private void approachPlayer(){
        stopMoving();
        int x = 0, y = 0;

        if(gameBoard.getDefaultPlayerCellX() - getCellX() > 0){
            x = 1;
        }
           else if( gameBoard.getDefaultPlayerCellX() - getCellX() < 0){
            x = -1;
        }

        if(gameBoard.getDefaultPlayerCellY() - getCellY() > 0){
            y = 2;
        }
        else if(gameBoard.getDefaultPlayerCellY() - getCellY() < 0){
            y = -2;
        }

        if(checkMoveValidation(x) && checkMoveValidation(y)){
            int i = random.nextInt(1);
            if( i == 0){
                setYDir(y);
            }else{
                setXDir(x);
            }
            return;
        }

        if(checkMoveValidation(x)){
            setXDir(x);
            return;
        }

        setYDir(y);
    }

    public void step(){

        if(!this.move()){
            chooseDirectionRandomly(1,1,1,1);
            numberOfSteps = 0;
        }else{
            if(++numberOfSteps >= cellDimension){
                approachPlayer();
            }
        }

    }

}
