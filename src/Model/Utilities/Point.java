package Model.Utilities;

import java.io.PrintStream;
import java.util.Scanner;

public class Point {
    private int x;
    private int y;

    //
    public int getX(){
        synchronized (this){
            return x;
        }
    }

    public int getY(){
        synchronized (this) {
            return y;
        }
    }

    public void setX(int x) {
        synchronized (this) {
            this.x = x;
        }
    }

    public void setY(int y) {
        synchronized(this) {
            this.y = y;
        }
    }

    public void addX(int x){
        this.setX(this.x + x);
    }

    public void addY(int y){
        this.setY(this.y + y);
    }
    //
    public Point(int x , int y){
        this.x = x;
        this.y = y;
    }

    public Point(Scanner scanner){
        this.load(scanner);
    }

    //
    public void save(PrintStream printer){
        printer.println(this.getX() + " " + this.getY());
    }

    public void load(Scanner scanner){
        this.setX(scanner.nextInt());
        this.setY(scanner.nextInt());
    }

}
