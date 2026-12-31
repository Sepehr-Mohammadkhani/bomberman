package Model.GameBoardAndContents;

import Model.GameBoardAndContents.Contents.Door;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelFour;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelThree;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.LevelOne;
import Model.GameBoardAndContents.Contents.Bomb;
import Model.GameBoardAndContents.Contents.Cell.CellState;
import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.Creature;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelTwo;
import Model.GameBoardAndContents.Contents.MovingObjects.MovingObject;
import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.GameBoardAndContents.Contents.PowerUps.*;
import Model.Utilities.Point;
import Model.Utilities.Serializable;
import SinglePlayer.GamePanel;
import View.Renderers.GameRenderer;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class GameBoard implements Serializable {

    protected Point dimensions;
    protected int gameCellDimension;

    protected GameCell[][] cells;
    protected ArrayList<GameCell> explodingCells;

    protected ArrayList<Player> players = new ArrayList<>();

    protected ArrayList<Creature> creatures;
    protected int numberOfCreatures = 0;
    protected int level = 1;

    private Random random = new Random();


    private GamePanel panel;

    protected ArrayList<Bomb> bombs;

    protected ArrayList<PowerUp> powerUps ;
    protected ArrayList<PowerUp> availablePowerUps;

    protected Door door;
    private boolean doorFound = false;

    public GameBoard(){
        GameBoardContent.setGameBoard(this);
    }

    public GameBoard(Point dimensions){
        this.cells = new GameCell[dimensions.getX()][dimensions.getY()];
        this.dimensions = dimensions;
        this.gameCellDimension = GameCell.getDimension();

        this.players.add(new Player(0));
        this.init();

        GameBoardContent.setGameBoard(this);
    }

    protected void init(){
        this.instantiateArrays();

        this.initCells();
        this.initCreatures();
        this.initPowerUps();
        this.initDoor();


    }

    private void instantiateArrays(){
        cells = new GameCell[dimensions.getX()][dimensions.getY()];
        explodingCells = new ArrayList<>();
        creatures = new ArrayList<>();
        powerUps = new ArrayList<>();
        bombs = new ArrayList<>();
        availablePowerUps = new ArrayList<>();

    }

    private void initCells(){
        for(int i=0 ; i< dimensions.getX() ; i++){
            for(int j=0 ; j< dimensions.getY(); j++){
                Point point = new Point(i , j);
                GameCell cell;
                if(i % 2 == 1 && j % 2 == 1){
                    cell  = new GameCell(point, CellState.WALLED);
                }
                else if ( i < 2 && j <2){
                    cell  = new GameCell(point, CellState.EMPTY);
                }
                // empty to stone ration is four
                else{
                    Random rand = new Random();
                    int n = rand.nextInt(4);
                    CellState state;
                    if( n == 0){
                        state = CellState.STONED;
                    }
                    else {
                        state = CellState.EMPTY;
                    }
                    cell = new GameCell(point, state);
                }
                cells[i][j] = cell;
            }
        }
    }

    protected Point randomAvailableLocation(CellState state , int xLowerBound , int yLowerBound){
        int nextX = random.nextInt(dimensions.getX());
        int nextY = random.nextInt(dimensions.getY());
        while(getCell(nextX, nextY).getState() != state || nextX < xLowerBound || nextY < yLowerBound) {
            nextX = random.nextInt(dimensions.getX());
            nextY = random.nextInt(dimensions.getY());
        }
        return new Point(gameCellDimension * nextX , gameCellDimension * nextY);
    }

    protected void initCreatures(){
        numberOfCreatures = Math.min(dimensions.getX() , dimensions.getY());
        int scale = level < 5 ? 1 : level / 4;
        for( int i = 0 ; i < numberOfCreatures ; i++) {

            Creature creature;
            Point point = randomAvailableLocation(CellState.EMPTY , 3 , 3);
            if (i < scale * numberOfCreatures / level) {
                creature = new LevelOne(point);
            }
            else if( i < 2 * scale * numberOfCreatures / level )
                creature = new LevelTwo(point);
            else if ( i < 3 * scale * numberOfCreatures / level )
                creature = new LevelThree(point);
            else
                creature = new LevelFour(point);

            this.creatures.add(creature);
        }

        int creatureIncrement = level < 5 ? 0 : numberOfCreatures / 25;
        numberOfCreatures += creatureIncrement;
        for(int i = 0 ; i < creatureIncrement ; i++){
            Creature creature = null;
            Point point = randomAvailableLocation(CellState.EMPTY , 3 , 3);
            switch (random.nextInt(3)){
                case 0 : creature = new LevelOne(point);break;
                case 1 : creature = new LevelTwo(point);break;
                case 2 : creature = new LevelThree(point);break;
                case 3 : creature = new LevelFour(point);break;
            }

            this.creatures.add(creature);
        }
    }

    private void initPowerUps(){
        int numberOfPowers = Math.min(2 * numberOfCreatures , dimensions.getX() * dimensions.getY() / 20);
        for(int i = 0 ; i < numberOfPowers ; i++) {
            PowerUp power = null;
            Point point = randomAvailableLocation(CellState.STONED , 0 , 0);
            switch (random.nextInt(10)){
                case 0 : power = new ChangeBomb(0 , point, true);break;
                case 1 : power = new ChangeBomb(0,  point , false);break;
                case 2 : power = new ChangePoints(0 , point , true);break;
                case 3 : power = new ChangePoints(0 , point , false);break;
                case 4 : power = new ChangeRadius(0 , point , true);break;
                case 5 : power = new ChangeRadius(0 , point , false);break;
                case 6 : power = new ChangeSpeed(0 , point , true);break;
                case 7 : power = new ChangeSpeed(0 , point , false);break;
                case 8 : power = new ControlBomb(0, point);break;
                case 9 : power = new Ghost(0 , point);break;
            }
            cells[point.getX() / gameCellDimension][point.getY() / gameCellDimension].setPowerUp(power);
            this.powerUps.add(power);
        }

    }

    public boolean isPowerUpFound(PowerUp pu){
        return availablePowerUps.contains(pu);
    }

    private void initDoor(){
        Point point = randomAvailableLocation(CellState.STONED ,  0 ,  0);
        Door door = new Door(point);
        this.door = door;
        cells[point.getX() /   gameCellDimension][point.getY() /  gameCellDimension].setDoor(true);
        System.out.println("Door Init : " + point.getX() /   gameCellDimension + " , " + point.getY() /   gameCellDimension);

    }

    public boolean isDoorFound(){
        return doorFound;
    }

    public void setDoorFound(){
        doorFound = true;
    }

    public Door getDoor(){
        return door;
    }

    public void setPanel(GamePanel panel){
        this.panel = panel;
    }

    protected void setLevel(int level){
        players.get(0).stopMoving();
        players.get(0).setToStart();
        try{
            Thread.sleep(50);
        }catch(InterruptedException e){
            System.out.println("step thread at setting level was interrupted");
        }

        this.init();
        panel.setLevel(level , players.get(0).getPoints());
        this.level = level;

    }

    private void gameOver(){
        panel.gameOver(level , players.get(0).getPoints());
    }

    protected boolean checkMovingObjectDeathFromExplosion(MovingObject mo){
        if(cells[mo.getX() / gameCellDimension][mo.getY() / gameCellDimension].getExploding()){
            addPlayerPoints(mo.getKillPoints() , cells[mo.getX() / gameCellDimension][mo.getY() / gameCellDimension].getBombOwnerCode());
            return true;
        }
        else if(cells[(mo.getX() + mo.getScale()) /gameCellDimension][ (mo.getY() + mo.getScale()) / gameCellDimension].getExploding()){
            addPlayerPoints(mo.getKillPoints() , cells[(mo.getX() + mo.getScale()) /gameCellDimension][ (mo.getY() + mo.getScale()) / gameCellDimension].getBombOwnerCode());
            return true;
        }

        return false;
    }


    protected void addContent(GameBoardContent content){
        synchronized(this) {
            if (content instanceof Creature) {
                this.creatures.add((Creature) content);
            }

            else if (content instanceof Player) {
                this.players.add((Player) content);
            }

            else if (content instanceof Bomb) {
                this.bombs.add((Bomb) content);
            }

            else if(content instanceof PowerUp){
                this.powerUps.add((PowerUp) content);
            }

            else if(content instanceof Door){
                this.door = (Door)content;
            }
        }
    }

    protected void removeChangingContent(PermanentChangingContent content){
        synchronized(this) {
            if (content instanceof Player) {
                this.players.remove(content);
            }

            if (content instanceof Creature) {
                this.creatures.remove(content);
            }
            if (content instanceof Bomb) {
                this.bombs.remove(content);
            }
        }
    }

    public void addBomb(Bomb bomb){
        this.addContent(bomb);
    }

    public void addAvailablePowerUp(PowerUp pu){
        availablePowerUps.add(pu);
    }

    public void removePowerUp(PowerUp pu) {
        powerUps.remove(pu);
        availablePowerUps.remove(pu);
    }

    public void explosion(Bomb bomb){
        this.setExplodingCells(bomb);

        this.removeChangingContent(bomb);
    }

    protected void setExplodingCells(Bomb bomb){
        long explosionProgressDelay = 200, explosionLastForEachCell = 2000;
        int range = bomb.getRange(), explosionX = bomb.getCell().getX(), explosionY = bomb.getCell().getY();
        players.get(bomb.getOwnerId()).removeExplodedBomb();
        bomb.getCell().setBombed(false);

        for(int  i = 0 ; i <= range ; i++) {
            if(explosionX + i >= 0 && explosionX + i < dimensions.getX()){
                if(getCell((explosionX + i) , explosionY).startExplosion( explosionProgressDelay * i , explosionLastForEachCell , bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX + i, explosionY));
                }
                if(getCell(explosionX + i , explosionY).getState() != CellState.EMPTY)
                    break;
            }
        }

        for(int  i = 1 ; i <= range ; i++) {
            if(explosionX - i >= 0 && explosionX - i < dimensions.getX()){
                if(getCell((explosionX - i) , explosionY).startExplosion( explosionProgressDelay * i , explosionLastForEachCell , bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX - i, explosionY));
                }
                if(getCell(explosionX - i , explosionY).getState() != CellState.EMPTY)
                    break;
            }
        }

        for(int  i = 1 ; i <= range ; i++) {
            if(explosionY + i >= 0 && explosionY + i < dimensions.getY()){
                if(getCell(explosionX  , explosionY + i).startExplosion( explosionProgressDelay * i , explosionLastForEachCell , bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX, explosionY + i));
                }
                if(getCell(explosionX , explosionY + i).getState() != CellState.EMPTY)
                    break;
            }
        }

        for(int  i = 1 ; i <= range ; i++) {
            if(explosionY - i >= 0 && explosionY - i < dimensions.getY()){
                if(getCell(explosionX , explosionY - i).startExplosion( explosionProgressDelay * i , explosionLastForEachCell , bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX, explosionY - i));
                }
                if(getCell(explosionX , explosionY - i).getState() != CellState.EMPTY)
                    break;
            }
        }

    }

    //getters
    public ArrayList<Player> getPlayers() {
        return players;
    }

    public GameCell[][] getCells() {
        return cells;
    }

    public ArrayList<GameCell> getExplodingCells(){
        return explodingCells;
    }

    public ArrayList<Creature> getCreatures(){
        return creatures;
    }

    public GameCell getCell(int x, int y){
        if( x < 0 || x >= dimensions.getX() ||
                y < 0 || y >= dimensions.getY())
            return null;
        return cells[x][y];
    }
    public GameCell getCell(Point point){
        if( point.getX() < 0 || point.getX() >= dimensions.getX() ||
                point.getY() < 0 || point.getY() >= dimensions.getY())
            return null;
        return cells[point.getX()][ point.getY()];

    }

    public int getMaxHeight(){
        return this.dimensions.getY()*  gameCellDimension;
    }

    public int getMaxWidth(){
        return this.dimensions.getX()*  gameCellDimension;
    }


    public ArrayList<Bomb> getBombs(){
        return bombs;
    }

    public Player getPlayerById(int id){
        return players.get(id);
    }

    public void addPlayerPoints(int delta , int playerCode){
        players.get(playerCode).addPoints(delta);
    }

    public int getDefaultPlayerCellX(){
        return players.get(0).getCell().getX();
    }

    public int getDefaultPlayerCellY(){
        return players.get(0).getCell().getY();
    }

    public ArrayList<PowerUp> getAvailablePowerUps(){
        return availablePowerUps;
    }

    private ArrayList<GameBoardContent> getContents(){
        ArrayList<GameBoardContent> contents = new ArrayList<>();
        for(int i = 0 ; i < dimensions.getX() ; i++){
            for(int j = 0 ; j < dimensions.getY() ; j++){
                contents.add(cells[i][j]);
            }
        }
        contents.addAll(players);
        contents.addAll(bombs);
        contents.addAll(creatures);
        contents.addAll(powerUps);
        contents.add(door);
        return contents;
    }

    // if contents change while being iterated, a concurrent modification exception is thrown; step is synchronized with adding and removing content

    public void step() {
        synchronized (this) {
            this.bombsStep();
            this.playersStep();
            this.creatureStep();
            this.explodingCellsStep();
            this.availablePowerUpsStep();
            this.isLevelFinished();
        }
    }


    private void bombsStep(){
        for (int i = 0 ; i < bombs.size() ; i++) {
            bombs.get(i).step();
        }
    }

    protected void playersStep(){
        players.get(0).step();
        if(checkMovingObjectDeathFromExplosion(players.get(0))){
            players.get(0).die();
            this.setLevel(level);
        }
        if(players.get(0).hasNotLife()){
            this.gameOver();
        }

    }

    protected void creatureStep(){
            for (int i = 0; i < creatures.size(); i++) {
                creatures.get(i).step();
                if (Math.max(Math.abs(creatures.get(i).getX() - players.get(0).getX()), Math.abs(creatures.get(i).getY() - players.get(0).getY()))
                        < GameRenderer.getPlayerDimension() - 3) {
                    players.get(0).die();
                    this.setLevel(level);
                }

                if(checkMovingObjectDeathFromExplosion(creatures.get(i))){
                    creatures.remove(i);
                }
            }

    }

    protected void explodingCellsStep(){
        for (int i = 0 ; i < explodingCells.size() ; i++) {
            if(!explodingCells.get(i).explosionProgress())
                explodingCells.remove(i);
        }

    }

    private void availablePowerUpsStep(){
        for( int i = 0 ; i < availablePowerUps.size() ; i ++){
            if(players.get(0).getCellX() == availablePowerUps.get(i).getX() / gameCellDimension && players.get(0).getCellY() == availablePowerUps.get(i).getY() / gameCellDimension){
                availablePowerUps.get(i).doAction();
                cells[availablePowerUps.get(i).getX() / gameCellDimension][availablePowerUps.get(i).getY() / gameCellDimension].removePowerUp();
                removePowerUp(availablePowerUps.get(i));
                //availablePowerUps.remove(availablePowerUps.get(i));
            }
        }

    }

    protected void isLevelFinished(){
        if(doorFound && creatures.size() == 0 && getDefaultPlayerCellX() == door.getX() /  gameCellDimension && getDefaultPlayerCellY() == door.getY() /  gameCellDimension ){
            this.setLevel(++level);
        }

    }



    //
    public void load(Scanner scanner){
        this.loadInit(scanner);
        int numberOfContents = scanner.nextInt();
        System.out.println("load contents number " + numberOfContents);
        for(int i = 0 ; i < numberOfContents ; i++){

            String next = scanner.nextLine();
            System.out.println(next);
            GameBoardContent nextContent = null;

            if(next.equals("GameCell")){
                nextContent = new GameCell(scanner);
                cells[nextContent.getX()][nextContent.getY()] = (GameCell)nextContent;
                if(((GameCell) nextContent).isBombed() || ((GameCell) nextContent).getExploding()){
                    this.explodingCells.add((GameCell)nextContent);
                }
                continue;
            }

            else if(next.equals("Creature")){
                switch (scanner.nextInt()){
                    case 1 : nextContent = new LevelOne(scanner);break;
                    case 2 : nextContent = new LevelTwo(scanner);break;
                    case 3 : nextContent = new LevelThree(scanner);break;
                    case 4 : nextContent = new LevelFour(scanner);break;
                }
            }

            else if(next.equals("PowerUp")){
                switch (scanner.nextInt()){
                    case 1 : nextContent = new ChangeBomb(scanner);break;
                    case 2 : nextContent = new ChangePoints(scanner);break;
                    case 3 : nextContent = new ChangeRadius(scanner);break;
                    case 4 : nextContent = new ChangeSpeed(scanner);break;
                    case 5 : nextContent = new ControlBomb(scanner);break;
                    case 6 : nextContent = new Ghost(scanner);break;
                }
                if(scanner.nextBoolean()){
                    this.addAvailablePowerUp((PowerUp)nextContent);
                }
                cells[nextContent.getX() / gameCellDimension][nextContent.getY() / gameCellDimension].setPowerUp((PowerUp)nextContent);
            }

            else if(next.equals("Player")){
                nextContent = new Player(scanner);
            }

            else if(next.equals("Bomb")){
                nextContent = new Bomb(scanner);
                players.get(((Bomb) nextContent).getOwnerId()).addBomb((Bomb)nextContent);
            }

            else if(next.equals("Door")){
                nextContent = new Door(scanner);
                if(scanner.nextBoolean()) {
                    this.setDoorFound();
                }
                cells[nextContent.getX() / gameCellDimension][ nextContent.getY() / gameCellDimension].setDoor(true);
            }

            else{
                i--;
                continue;
            }

            this.addContent(nextContent);
        }
    }

    private void loadInit(Scanner scanner){
        players = new ArrayList<>();
        this.instantiateArrays();
        this.level = scanner.nextInt();
        System.out.println("level :" + level);
        this.numberOfCreatures = Math.min(dimensions.getX() , dimensions.getY());
        for( int i = 4 ; i <= level ; i++){
            numberOfCreatures += numberOfCreatures / 20;
        }
    }

    public void save(PrintStream printer){
        this.dimensions.save(printer);
        printer.println(this.level);
        printer.println(this.getContents().size());
        System.out.println(this.getContents().size());
        for( GameBoardContent content: this.getContents()){
            content.save(printer);
        }
    }

}
