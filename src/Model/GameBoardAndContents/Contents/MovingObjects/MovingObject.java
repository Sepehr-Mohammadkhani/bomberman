package Model.GameBoardAndContents.Contents.MovingObjects;

import Model.GameBoardAndContents.Contents.Cell.CellState;
import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.GameBoard;
import Model.GameBoardAndContents.GameBoardContent;
import Model.GameBoardAndContents.PermanentChangingContent;
import Model.Utilities.Point;

import java.util.Scanner;

public abstract class MovingObject extends PermanentChangingContent {
    //protected Point corner1 , corner2 , corner3, corner4;
    protected boolean mu = false, md = false , mr = false, ml =  false;
    protected int movingSpeed;
    protected boolean isGhost = false;
    protected boolean wall = false;
    protected int scale;

    protected static int cellDimension;

    public MovingObject(Point location, int scale, int cellDimensionToMovingSpeedRatio){
        super(location);
        cellDimension = GameCell.getDimension();
        this.scale = scale;
        this.movingSpeed = cellDimension / cellDimensionToMovingSpeedRatio;
    }

    public void setMu(boolean mu) {
        this.mu = mu;
    }

    public boolean getMu(){
        return mu;
    }

    public void setMd(boolean md) {
        this.md = md;
    }

    public boolean getMd(){
        return md;
    }

    public void setMr(boolean mr) {
        this.mr = mr;
    }

    public boolean getMr(){
        return mr;
    }

    public void setMl(boolean ml) {
        this.ml = ml;
    }

    public boolean getMl(){
        return ml;
    }

    public GameCell getCell(){
        int cellDim = GameCell.getDimension();
        int x = location.getX(), y = location.getY();
        return gameBoard.getCell(x / cellDim , y / cellDim);

    }

    public int getCellX(){
        return getCell().getX();
    }

    public int getCellY(){
        return getCell().getY();
    }

    private boolean checkInBounds(Point corner){
        return corner != null && corner.getX() >= 0 && corner.getY() >= 0 && corner.getY() < gameBoard.getMaxHeight() && corner.getX() < gameBoard.getMaxWidth();
    }

    protected boolean checkMoveValidation(int direction){
        Point corner1 = new Point(location.getX() , location.getY());
        Point corner2 = new Point(location.getX() + scale, location.getY());
        Point corner3 = new Point(location.getX() , location.getY() + scale);
        Point corner4 = new Point(location.getX() + scale, location.getY() + scale);

        Point corner = null, cornerPrime = null;

        switch (direction){
            case 1 :
                corner = corner2;
                cornerPrime = corner4;
                corner.addX(movingSpeed);
                cornerPrime.addX(movingSpeed);
                break;
            case 2 :
                corner = corner1;
                cornerPrime = corner2;
                corner.addY(-movingSpeed);
                cornerPrime.addY(-movingSpeed);
                break;
            case -1:
                corner = corner1;
                cornerPrime = corner3;
                corner.addX(-movingSpeed);
                cornerPrime.addX(-movingSpeed);
                break;
            case -2 :
                corner = corner3;
                cornerPrime = corner4;
                corner.addY(movingSpeed);
                cornerPrime.addY(movingSpeed);
                break;

        }
        if(!checkInBounds(corner) || !checkInBounds(cornerPrime)){
            return false;
        }
        GameCell cell1= getCellByObjectLocation(corner);
        GameCell cell2 = getCellByObjectLocation(cornerPrime);

        if((cell1.isBombed() && cell1 != getCell()) || (cell2.isBombed() && cell2 != getCell()))
            return false;
        if(cell1.getState() == CellState.EMPTY && cell2.getState() == CellState.EMPTY )
            return true;
        if((cell1.getState() != CellState.STONED && cell1.getState() != CellState.STONED) && wall){
            return true;
        }

        return false;
    }

    public void permanentChange(Scanner scanner){
        mu = scanner.nextBoolean();
        md = scanner.nextBoolean();
        ml = scanner.nextBoolean();
        mr = scanner.nextBoolean();
        location.setX(scanner.nextInt());
        location.setY(scanner.nextInt());
    }

    public void stopMoving(){
        setMd(false);
        setMl(false);
        setMr(false);
        setMu(false);
    }



    protected boolean move(){

        /* creatures just can move in one direction and move func returns their move validation in that direction but player can move in two directions and
           in that case, func returns move validation in y axis.
         */

        int dirToReturnMoveValidation = 0;

        if(mu && checkMoveValidation(2)){
            location.addY(-movingSpeed);
            dirToReturnMoveValidation = 2;
        }
        if(md && checkMoveValidation(-2)){
            location.addY(movingSpeed);
            dirToReturnMoveValidation = -2;
        }
        if(mr && checkMoveValidation(1)){
            location.addX(movingSpeed);
            dirToReturnMoveValidation = 1;
        }
        if(ml && checkMoveValidation(-1)){
            location.addX(-movingSpeed);
            dirToReturnMoveValidation = -1;
        }

        return checkMoveValidation(dirToReturnMoveValidation);
    }

    public abstract int getKillPoints();

    public int getScale(){
        return scale;
    }

//    public boolean checkDeathFromExplosion(){
//        if(gameBoard.getCell(location.getX() / cellDimension , location.getY() / cellDimension).getExploding()) {
//            this.getKillPoints(gameBoard.getCell(location.getX() / cellDimension , location.getY() / cellDimension).getBombOwnerCode());
//            return true;
//        }
//
//        if(gameBoard.getCell((location.getX() + scale) /cellDimension , (location.getY() + scale) / cellDimension).getExploding()){
//            this.getKillPoints(gameBoard.getCell((location.getX() + scale) /cellDimension , (location.getY() + scale) / cellDimension).getBombOwnerCode());
//            return true;
//        }
//        return false;
//    }

}
