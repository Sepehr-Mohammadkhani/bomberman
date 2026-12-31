package Multiplayer.Server;

import Model.GameBoardAndContents.Contents.Bomb;
import Model.GameBoardAndContents.Contents.Cell.CellState;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelFour;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelThree;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelTwo;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.Creature;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.LevelOne;
import Model.GameBoardAndContents.Contents.MovingObjects.MovingObject;
import Model.GameBoardAndContents.Contents.MovingObjects.Player;
import Model.GameBoardAndContents.Contents.PowerUps.PowerUp;
import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;
import View.Renderers.GameRenderer;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class ServerGameBoard extends GameBoard {
    private int maxNumberOfPlayers;
    private boolean gameInProgress = true;
    private ArrayList<Scanner> inputs = new ArrayList<>();
    private ArrayList<PrintStream> outputs = new ArrayList<>();
    private static ArrayList<Class> creaturesClass = new ArrayList<Class>(){{
        this.add(LevelOne.class);
        this.add(LevelTwo.class);
        this.add(LevelThree.class);
        this.add(LevelFour.class);
    }};


    private StringBuilder outputPacket = new StringBuilder();
    private int changedObjects = 0;
    // players that aren't dead in current round :
    private ArrayList<Player> inGamePlayers = new ArrayList<>();

    public ServerGameBoard(Point dimensions , int maxNumberOfPlayers , PrintStream printer , Scanner scanner){
        super(dimensions);
        this.maxNumberOfPlayers = maxNumberOfPlayers;
        this.inGamePlayers.add(super.players.get(0));
        inputs.add(scanner);
        scanner.nextLine();
        outputs.add(printer);
        this.getGame(outputs.get(0));
    }

    protected void initCreatures(){
        numberOfCreatures = Math.min(dimensions.getX() , dimensions.getY());
        int creatureIncrement = level < 5 ? 0 : numberOfCreatures / 25;
        numberOfCreatures += creatureIncrement;
        Random random = new Random();
        for(int i = 0 ; i < numberOfCreatures ; i++){
            Point point = randomAvailableLocation(CellState.EMPTY , 3 , 3);
            int creatureChooser = random.nextInt(creaturesClass.size());
            Class creature = creaturesClass.get(creatureChooser);
            Constructor cons = null;
            try {
                cons = creature.getConstructor(Point.class);
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
            try {
                Creature creature1 = (Creature)cons.newInstance(point);
                if(creature1.getEntryLevel() > super.level){
                    i--;
                    continue;
                }
                creatures.add(creature1);
            } catch (InstantiationException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    public static void addCreature(Class newCreature){
        if(Creature.class.isAssignableFrom(newCreature))
            creaturesClass.add(newCreature);
    }

    public boolean addClient(PrintStream out , Scanner in){
        synchronized (this) {

            if (outputs.size() < maxNumberOfPlayers) {
                inputs.add(in);
                in.nextLine();
                outputs.add(out);
                out.println(outputs.size() - 1);
                out.flush();
                this.getGame(outputs.get(outputs.size() - 1));

                Player player = new Player(players.size());
                players.add(player);
                inGamePlayers.add(player);
                outputPacket.append("Player" + '\n' + (players.size() - 1) + " 3" + '\n');
                changedObjects++;

                System.out.println("hmmm adding");
                return true;
            }
            return false;
        }
    }

    public void getGame(PrintStream outputStream){
        super.save(outputStream);
        System.out.println("sent");
    }


    protected void setLevel(int level){
//        outputPacket.setLength(0);
//        changedObjects = 1;
        super.init();
        for(int i = 0 ; i < inGamePlayers.size() ; i ++){
            inGamePlayers.get(i).stopMoving();
            Point point = new Point(0 , 0);
            while (isThereMovingObjectAround(point)){
                point = super.randomAvailableLocation(CellState.EMPTY , 0 , 0);
            }
            inGamePlayers.get(i).setX(point.getX() * gameCellDimension);
            inGamePlayers.get(i).setY(point.getY() * gameCellDimension);

//            outputPacket.append("Player" + '\n' + i);
//            changeMovingObject(inGamePlayers.get(i));
//            changedObjects++;
        }

        super.level = level;
        outputPacket.append("Set Level" + '\n' + level + '\n');
        changedObjects++;
        this.sendChanges();
        gameInProgress = false;
        for (PrintStream output : outputs) {
            super.save(output);
        }
        gameInProgress = true;

    }

    private boolean isThereMovingObjectAround(Point point){
        ArrayList<MovingObject> movingObjects = new ArrayList<>();
        movingObjects.addAll(inGamePlayers);
        movingObjects.addAll(creatures);
        for(MovingObject mo : movingObjects){
            if(Math.abs(mo.getCellX() - point.getX() / gameCellDimension) + Math.abs(mo.getCellY() - point.getY() / gameCellDimension) < 3)
                return true;
        }
        return false;
    }

    // game renderer must only render in game players
    public ArrayList<Player> getPlayers(){
        return inGamePlayers;
    }

    private void removeInGamePlayer(int index){
        System.out.println("remove " + index);
        inGamePlayers.get(index).setInGame(false);
        inGamePlayers.remove(index);
        outputPacket.append("Player" + '\n' + index + " 2" + '\n');
        changedObjects++;
    }

    public void addBomb(Bomb bomb){
        super.addBomb(bomb);
        outputPacket.append("Bomb" + '\n' + "new ");
        outputPacket.append(bomb.save());
        changedObjects++;
    }


    public void explosion(Bomb bomb){
        this.setExplodingCells(bomb);
        outputPacket.append("Bomb" + '\n' + "remove " + bombs.indexOf(bomb) + '\n');
        changedObjects++;
        super.removeChangingContent(bomb);

    }

    protected void setExplodingCells(Bomb bomb){
        long explosionProgressDelay = 200, explosionLastForEachCell = 2000;
        int range = bomb.getRange(), explosionX = bomb.getCell().getX(), explosionY = bomb.getCell().getY();
        String defaultAddingString = "Exploding Cell" + '\n' + "add ";

        players.get(bomb.getOwnerId()).removeExplodedBomb();
        bomb.getCell().setBombed(false);

        for(int  i = 0 ; i <= range ; i++) {
            if(explosionX + i >= 0 && explosionX + i < dimensions.getX()){
                if(getCell((explosionX + i) , explosionY).startExplosion( explosionProgressDelay * i , explosionLastForEachCell , bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX + i, explosionY));
                    outputPacket.append(defaultAddingString + (explosionX + i) + ' ' + explosionY + '\n');
                    changedObjects++;
                }
                if(getCell(explosionX + i , explosionY).getState() != CellState.EMPTY)
                    break;
            }
        }

        for(int  i = 1 ; i <= range ; i++) {
            if(explosionX - i >= 0 && explosionX - i < dimensions.getX()){
                if(getCell((explosionX - i) , explosionY).startExplosion( explosionProgressDelay * i , explosionLastForEachCell, bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX - i, explosionY));
                    outputPacket.append(defaultAddingString + (explosionX - i) + ' ' + explosionY + '\n');
                    changedObjects++;
                }
                if(getCell(explosionX - i , explosionY).getState() != CellState.EMPTY)
                    break;
            }
        }

        for(int  i = 1 ; i <= range ; i++) {
            if(explosionY + i >= 0 && explosionY + i < dimensions.getY()){
                if(getCell(explosionX  , explosionY + i).startExplosion( explosionProgressDelay * i , explosionLastForEachCell, bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX, explosionY + i));
                    outputPacket.append(defaultAddingString + explosionX + ' ' + (explosionY + i) + '\n');
                    changedObjects++;
                }
                if(getCell(explosionX , explosionY + i).getState() != CellState.EMPTY)
                    break;
            }
        }

        for(int  i = 1 ; i <= range ; i++) {
            if(explosionY - i >= 0 && explosionY - i < dimensions.getY()){
                if(getCell(explosionX , explosionY - i).startExplosion( explosionProgressDelay * i , explosionLastForEachCell, bomb.getOwnerId())) {
                    explodingCells.add(getCell(explosionX, explosionY - i));
                    outputPacket.append(defaultAddingString + explosionX + ' ' + (explosionY - i) + '\n');
                    changedObjects++;
                }
                if(getCell(explosionX , explosionY - i).getState() != CellState.EMPTY)
                    break;
            }
        }
    }

    public void setDoorFound(){
        super.setDoorFound();
        outputPacket.append("Door" + '\n');
        changedObjects++;
    }

    protected void explodingCellsStep(){
        for(int i = 0 ; i < explodingCells.size() ; i++){
            if(explodingCells.get(i).explosionProgress()) {
                outputPacket.append("Exploding Cell" + '\n' + "change " + i + ' ' + explodingCells.get(i).getExploding() + '\n');
            }
            else{
                outputPacket.append("Exploding Cell" + '\n' + "remove " + i + ' ' + explodingCells.get(i).getState() + '\n');
                super.explodingCells.remove(i);
            }
            changedObjects++;
        }
    }

    public void removePowerUp(PowerUp p){
        outputPacket.append("PowerUp" + '\n' + "remove " + super.powerUps.indexOf(p) + '\n');
        super.removePowerUp(p);
        changedObjects++;
    }

    public void addAvailablePowerUp(PowerUp p){
        super.addAvailablePowerUp(p);
        outputPacket.append("PowerUp" + '\n' + "setAvailable " + super.powerUps.indexOf(p) + '\n');
        changedObjects++;
    }

    protected void creatureStep(){
        for (int i = 0; i < creatures.size(); i++) {
            creatures.get(i).step();
            changedObjects++;
            outputPacket.append( "Creature" + '\n' + i);
            changeMovingObject(creatures.get(i));
            for(int j = 0 ; j < inGamePlayers.size() ; j++) {
                if (Math.max(Math.abs(creatures.get(i).getX() - players.get(j).getX()), Math.abs(creatures.get(i).getY() - players.get(j).getY()))
                        < GameRenderer.getPlayerDimension() - 7) {
                    //players.get(0).die();
                    //this.setLevel(super.getLevel());
                    removeInGamePlayer(j);
                }
            }

            if(super.checkMovingObjectDeathFromExplosion(creatures.get(i))){
                super.creatures.remove(i);
                outputPacket.append("Creature" + '\n' + i + " 2" + '\n');
                changedObjects++;
            }
        }

    }

    protected void playersStep(){
        for(int i = 0 ; i < inGamePlayers.size() ; i++){
            inGamePlayers.get(i).step();
            /* player changes packet has two types: (0) permanent changing attributes, (1) non permanent changing attribute. it is indicate after players code.
             after players code in non permanent changing attribute, an integer indicates number of player's changed attribute.
             */
            outputPacket.append("Player" + '\n' + i);
            changeMovingObject(inGamePlayers.get(i));
            changedObjects++;

            if(super.checkMovingObjectDeathFromExplosion(inGamePlayers.get(i))){
                removeInGamePlayer(i);
//                if(inGamePlayers.size() == 0){
//                    outputPacket.append("GameOver");
//                    changedObjects++;
//                    for(int l = 0 ; l < outputs.size() ; l++){
//                        outputs.get(i).close();
//                        inputs.get(i).close();
//                    }

//                }
            }

        }
    }

    private void changeMovingObject(MovingObject mo){
        outputPacket.append(" 0 " + mo.getMu() + " " + mo.getMd() + " " + mo.getMl() + " " + mo.getMr() + " " + mo.getX() + " " + mo.getY() + '\n');
    }

    protected void isLevelFinished(){
        if(isDoorFound() && creatures.size() == 0){
            for(int i = 0 ; i < inGamePlayers.size() ; i++){
                if(inGamePlayers.get(i).getCellX() == door.getX() / gameCellDimension && inGamePlayers.get(i).getCellY() == door.getY() / gameCellDimension){
                    this.setLevel(++level);
                }
            }
        }
    }

    public void sendChanges(){
        synchronized (this) {
            if (gameInProgress) {
                for (int i = 0; i < outputs.size(); i++) {
                    outputs.get(i).println(changedObjects);
                    outputs.get(i).println(outputPacket);
                    outputs.get(i).flush();
                }
                outputPacket.setLength(0);
                changedObjects = 0;
            }
        }
    }

    public void ClientActionListener(){
        synchronized (this) {
            if (gameInProgress) {
                for (int i = 0; i < inputs.size(); i++) {
          //          String str = inputs.get(i).nextLine();
          //          if(str.equals("leave")){
//                        int k = inputs.get(i).nextInt();
//                        if(k == -1){

                    try{
                        int k = inputs.get(i).nextInt();
                        if (players.get(i).isInGame()) {

                            for (int j = 0; j < k; j++) {
                                players.get(i).doActions(inputs.get(i));
                            }
                        }
                    }catch (NoSuchElementException e){
                        inputs.remove(i);
                        outputs.remove(i);
                        inGamePlayers.remove(players.get(i));
                        players.remove(i);
                        outputPacket.append("Player'\n'" + i + "4'\n'");
                        changedObjects++;
                        if(inputs.size() > 1){
                            i--;
                        }
                    }
                }
            }
        }
    }


    //public

}
