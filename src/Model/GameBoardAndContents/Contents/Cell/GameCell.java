package Model.GameBoardAndContents.Contents.Cell;

import Model.GameBoardAndContents.ChangingContent;
import Model.GameBoardAndContents.Contents.Door;
import Model.GameBoardAndContents.GameBoardContent;
import Model.Utilities.Point;
import Model.GameBoardAndContents.Contents.PowerUps.PowerUp;
import View.Renderers.GameRenderer;

import java.awt.*;
import java.io.PrintStream;
import java.util.Date;
import java.util.Scanner;
public class GameCell extends ChangingContent {
    private CellState state;
    private boolean exploding = false;
    private PowerUp powerUp = null;
    private boolean hasDoor = false;
    //private Bomb bomb = null;
    private boolean isBombed = false;
    private int bombOwnerCode;
    private long explosionLast;
    private long explosionDelay;
    private long lastCheck;
    private int renderX;
    private int renderY;


    private static int dimension = Toolkit.getDefaultToolkit().getScreenSize().width / 26;

    //constructors
    public GameCell(Point location , CellState state){
        super(location);
        this.state = state;
        renderX = getX() * GameCell.getDimension();
        renderY = getY() * GameCell.getDimension();
    }

    public GameCell(Scanner loader){
        super(new Point(loader));
        this.load(loader);
        lastCheck = new Date().getTime();
        renderX = getX() * GameCell.getDimension();
        renderY = getY() * GameCell.getDimension();
    }



    public boolean isBombed(){
        return isBombed;
    }

    public void setBombed(boolean bombed){
        isBombed = bombed;
    }

    public void setPowerUp(PowerUp pu){
        this.powerUp = pu;
    }

    public void setDoor(boolean hasDoor){
        this.hasDoor = hasDoor;
    }

    public boolean getExploding(){
        return exploding;
    }

    public void setExploding(boolean b){
        this.exploding = b;
    }

    public int getRenderX(){
        return renderX;
    }

    public int getRenderY(){
        return renderY;
    }

    public void removePowerUp(){
        this.powerUp = null;
    }

    public boolean startExplosion(long delay,long last , int bombOwnerCode){
        explosionDelay = delay;
        explosionLast = last;
        lastCheck = new Date().getTime();
        this.bombOwnerCode = bombOwnerCode;
        return !(state == CellState.WALLED);
    }

    public int getBombOwnerCode(){
        return bombOwnerCode;
    }

    public boolean explosionProgress(){
        if(exploding){
           return explode();
        }

        return waitToExplode();
    }

    private boolean explode(){
        explosionLast -= new Date().getTime() - lastCheck;
        lastCheck = new Date().getTime();
        if(explosionLast <= 0){
            exploding = false;
        }
        return exploding;
    }

    private boolean waitToExplode(){
        explosionDelay -= new Date().getTime() - lastCheck;
        lastCheck = new Date().getTime();
        if(explosionDelay <= 0) {

            if(state == CellState.EMPTY){
                exploding = true;
                if(powerUp != null) {
                    gameBoard.removePowerUp(powerUp);
                    powerUp = null;
                }
            }
            else if( state == CellState.STONED) {
                state = CellState.EMPTY;
                gameBoard.addPlayerPoints(10 , bombOwnerCode);
                if(powerUp != null) {
                    gameBoard.addAvailablePowerUp(powerUp);
                }

                if(hasDoor){
                    gameBoard.setDoorFound();
                }
                return false;
            }
        }

        return true;

    }

    public static int getDimension(){
        return dimension;
    }

    public CellState getState() {
        return state;
    }

    public void setState(String state){
        this.state = CellState.getStateByName(state);
    }

    public void doActions(Scanner scanner){
        String sc = scanner.next();
 //       System.out.println(sc);
        switch (Integer.parseInt(sc)){
            case 0 : // state
                state = CellState.getStateByName(scanner.next());break;
            case 1 : // is bombed
                isBombed = scanner.nextBoolean();break;
            case 2 : // exploding
                exploding = scanner.nextBoolean();break;
            case 3 : //explosion delay
                explosionDelay = scanner.nextLong();break;
            case 4 : //explosion last
                explosionLast = scanner.nextLong();break;
        }
    }


    //
    public void load(Scanner scanner){
        state = CellState.getStateByName(scanner.next());
        isBombed = scanner.nextBoolean();
        exploding = scanner.nextBoolean();
        explosionDelay = scanner.nextLong();
        explosionLast = scanner.nextLong();
        hasDoor = scanner.nextBoolean();
    }

    public void save(PrintStream printer){
        printer.println("GameCell");
        location.save(printer);
        printer.println(state);
        printer.println(isBombed);
        printer.println(exploding);
        printer.println(explosionDelay);
        printer.println(explosionLast);
        printer.println(hasDoor);
    }
}
