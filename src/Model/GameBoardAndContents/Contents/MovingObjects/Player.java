package Model.GameBoardAndContents.Contents.MovingObjects;

import Model.GameBoardAndContents.Contents.Bomb;
import Model.GameBoardAndContents.Contents.Cell.CellState;
import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.Contents.PowerUps.PowerUp;
import Model.GameBoardAndContents.GameBoardContent;
import Model.Utilities.Point;

import java.io.PrintStream;
import java.util.*;

public class Player extends MovingObject {

    private int code;
    // mu = moving up
    private int life = 3;
    private int points = 0;
    private int bombLimit = 1;
    private int bombRadius = 1;
  //  private int movingSpeed = cellDimension / 25;
    private boolean bombControl = false;
    private boolean isInGame = true;
    private ArrayList<Bomb> bombs;

 //   private static int scale = GameCell.getDimension() * 4 / 5 - 5;


    public Player(int code){
        super( new Point(10, 10), GameCell.getDimension() * 4 / 5 - 6,  25);
        //super.scale = 35;
       // code = GameBoardContent.gameBoard.getPlayers().size();
        bombs = new ArrayList<>();
        this.code = code;
    }

    public Player(Scanner loader){
        super(new Point(cellDimension / 5, cellDimension / 5), GameCell.getDimension() * 4 / 5 - 5 , 25);
        bombs = new ArrayList<>();
        this.load(loader);
    }
   //

    public int getCode(){
        return code;
    }

    public boolean isInGame(){
        return isInGame;
    }

    public void setInGame(boolean b){
        isInGame = b;
    }

    public void addBombLimit(int delta){
        this.bombLimit += delta;
        if(bombLimit <= 0)
            bombLimit = 1;
    }

    public void addBombRadius(int delta){
        bombRadius += delta;
        if(bombRadius <= 0)
            bombRadius = 1;
    }

    public void explodeBombManually(){
        if(bombControl) {
            if (bombs.size() >= 1)
                bombs.get(0).explodeManually();
        }
    }

    public void addPoints(int delta){
        points += delta;
        System.out.println(points);
    }

    public void addBomb(Bomb bomb){
        bombs.add(bomb);
    }

    public void setBombControl(boolean b){
        bombControl = b;
    }

    public boolean getBombControl(){
        return bombControl;
    }

    public void addSpeed(int delta){
        movingSpeed += delta * cellDimension / 50;
        if(movingSpeed <= cellDimension / 25)
            movingSpeed = cellDimension / 25;
    }

    public int getPoints(){
        return points;
    }

    public void setGhost(boolean ghost){
        isGhost = ghost;
    }


    public void plantBomb(){
        if(bombLimit > bombs.size()) {
            GameCell bombedCell = getCellByObjectLocation(getX() + scale / 2, getY() + scale / 2);
            if (!bombedCell.isBombed() && bombedCell.getState() == CellState.EMPTY) {
                Bomb bomb = new Bomb(bombRadius, bombedCell, code, bombs.size());
                bombedCell.setBombed(true);
                gameBoard.addBomb(bomb);
                this.bombs.add(bomb);
            }
        }
    }

//    public boolean checkPowerUp(PowerUp pu){
//        if(Math.max(Math.abs(pu.getX() - getX()), Math.abs(pu.getY() - getY()))
//                < cellDimension){
//            return true;
//        }
//        return false;
//    }

    public void removeExplodedBomb(){
        bombs.remove(0);
    }


    public void setToStart(){
        location.setX(cellDimension / 5);
        location.setY(cellDimension / 5);
        bombs = new ArrayList<>();
    }



    public void step() {
        //System.out.println(new Date().getTime());
        this.move();
    }

//    public void dieFromExplosion(int bombOwnerCode){
//        this.die();
//        if(bombOwnerCode != this.code)
//            gameBoard.addPlayerPoints(200 , bombOwnerCode);
//    }

    public int getKillPoints(){
        return 200;
    }

    public void die(){
        life--;
        points -= 400;
    }

    public boolean hasNotLife(){
        return life <= 0;
    }

    //

    public void doActions(Scanner scanner){
        String ne = scanner.next();
       // System.out.println(ne);
        int l = Integer.parseInt(ne);
        switch (l){
            case 0 : mu = scanner.nextBoolean();break;
            case 1 : md = scanner.nextBoolean();break;
            case 2 : ml = scanner.nextBoolean();break;
            case 3 : mr = scanner.nextBoolean() ;break;
            case 4 : location.setX(scanner.nextInt());location.setY(scanner.nextInt());break;
            case 5 : isGhost = scanner.nextBoolean();break;
            case 6 : movingSpeed = scanner.nextInt();break;
            case 7 : life = scanner.nextInt();break;
            case 8 : bombLimit = scanner.nextInt();break;

            case 9 : this.plantBomb();break;
            case 10 : this.explodeBombManually();break;


        }
    }

    public void load(Scanner scanner){
        code = scanner.nextInt();
        points = scanner.nextInt();
        location = new Point(scanner);
        movingSpeed = scanner.nextInt();
        life = scanner.nextInt();
        bombLimit = scanner.nextInt();
        bombControl = scanner.nextBoolean();
        bombRadius = scanner.nextInt();
        super.isGhost = scanner.nextBoolean();
//        int numberOfBombs = scanner.nextInt();
//        for( int i = 0 ; i < numberOfBombs ; i++){
//            Bomb bomb = new Bomb(scanner);
//            bombs.add(bomb);
//        }

    }

    public void save(PrintStream printer){
        printer.println("Player");
        printer.println(code);
        printer.println(points);
        location.save(printer);
        printer.println(movingSpeed);
        printer.println(life);
        printer.println(bombLimit);
        printer.println(bombControl);
        printer.println(bombRadius);
        printer.println(super.isGhost);
        printer.println(bombs.size());
//        for(Bomb bomb : this.bombs){
//            bomb.save(printer);
//        }

    }
}
