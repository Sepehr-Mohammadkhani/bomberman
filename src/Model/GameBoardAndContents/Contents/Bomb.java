package Model.GameBoardAndContents.Contents;

import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.PermanentChangingContent;
import Model.Utilities.Point;

import java.io.PrintStream;
import java.util.Date;
import java.util.Scanner;

public class Bomb extends PermanentChangingContent {

    private int ownerId;
    private int bombId;
    private int range = 1;
    private long timeDelay = 5000;
    private long originDate;
    private long timeLeft;
    private GameCell cell;
    private static int initialRadius = GameCell.getDimension() * 2 / 5;
    private int radius = initialRadius;
    public boolean increasing = true;
    public int numberOfPastSteps = 0;
    private boolean exploded = false;

    public Bomb(int range, GameCell cell, int ownerId, int bombId){
        super(new Point(cell.getX() , cell.getY()));
        originDate = new Date().getTime();
        this.ownerId = ownerId;
        this.bombId = bombId;
        this.range = range;
        this.cell = cell;
    }


    public Bomb(Scanner loader){
        super(new Point(loader));
        this.load(loader);
        originDate = new Date().getTime();
    }

    public int getOwnerId(){
        return ownerId;
    }

    public int getBombId(){
        return bombId;
    }

    public int getRange(){
        return this.range;
    }

    public int getRadius(){
        return radius;
    }

    public void setRadius(int radius){
        this.radius = radius;
    }

    public GameCell getCell(){
        return cell;
    }

    public long getTimeDelay(){
        return this.timeDelay;
    }

    public long getTimeLeft(){
        return timeLeft;
    }

    public int getInitialRadius(){
        return initialRadius;
    }

    public void explodeManually(){
        this.exploding();
    }

    // how to apply power ups safely?

    public void setRange(int newRange){
        this.range = newRange;
    }
    // how to explode

    public boolean isExploded(){
        return exploded;
    }

    private void exploding(){
        gameBoard.explosion(this);
        exploded = true;
    }

    public void step(){
        timeLeft = timeDelay - (new Date().getTime() - originDate);
        if (timeLeft <= 0 && !exploded || cell.getExploding()) {
            this.exploding();
        }
    }

    public void doActions(Scanner scanner){
        switch (scanner.nextInt()){
            case 0 : timeLeft = scanner.nextLong();break;
        }
    }

    //
    public void load(Scanner scanner){
        System.out.println(location.getX() + " " + location.getY());
        ownerId = scanner.nextInt();
        bombId = scanner.nextInt();
        range = scanner.nextInt();
        //timeDelay = scanner.nextInt();
        timeLeft = scanner.nextLong();
        originDate = new Date().getTime();
        cell = gameBoard.getCell(location);
//        gameBoard.addChangingContent(this);

    }

    public void save(PrintStream printer){
        printer.println("Bomb");
        location.save(printer);
        printer.println(ownerId);
        printer.println(bombId);
        printer.println(range);
        //printer.println(timeDelay);
        printer.println(timeLeft);
    }

    public String save(){
        StringBuilder s = new StringBuilder();
        s.append(location.getX() + " " + location.getY() + '\n');
        s.append(ownerId + " \n");
        s.append(bombId + " \n");
        s.append(range + " \n");
        s.append(timeLeft + " \n");
        return s.toString();
    }

}
