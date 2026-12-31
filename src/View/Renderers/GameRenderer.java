package View.Renderers;

import Model.GameBoardAndContents.Contents.Door;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelThree;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.LevelOne;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.ApprochingCreature.LevelTwo;
import Model.GameBoardAndContents.Contents.PowerUps.PowerUp;
import Model.GameBoardAndContents.GameBoard;
import Model.GameBoardAndContents.Contents.Bomb;
import Model.GameBoardAndContents.Contents.Cell.CellState;
import Model.GameBoardAndContents.Contents.Cell.GameCell;
import Model.GameBoardAndContents.Contents.MovingObjects.Creature.Creature;
import Model.GameBoardAndContents.Contents.MovingObjects.Player;

import Model.Utilities.Point;
import Multiplayer.Client.ClientGameBoard;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class GameRenderer {
    private int ownerCode = 0;

    private static int playerScale = GameCell.getDimension() * 4 / 5 - 2;
    private static int cellsX = GameCell.getDimension();
    private static int cellsY = GameCell.getDimension();
    private static int creaturesScale = cellsX;
    private int changePlayerPicDelay = 20;
    private int changeCreatureImageDefaultDelay = 40;
    private int changeLevelFourPicDefaultDelay = 30;

    private Point panelDimensions;
    private Point gameBoardDimensions;


    private ArrayList<Player> players;
    private int playersPicIndex;
    private ArrayList<Creature> creatures;
    private int defaultCreaturesImagesIndex = 0;
    private int levelFourImagesIndex = 0;
    private ArrayList<GameCell> gameCells;
    private ArrayList<Bomb> bombs;
    private ArrayList<PowerUp> powerUps;
    private ArrayList<GameCell> explodingCells;

    private Door door = null;

    private int playerRenderingDeltaX = 0;
    private int playerRenderingDeltaY = 0;

    private static java.awt.Dimension screenSize =    Toolkit.getDefaultToolkit().getScreenSize();

    private GameBoard gameBoard;
    private int gameCellDimension;

    private BufferedImage lOLeftImage = loadLeftImage("image\\level-one.png");
    private BufferedImage lORightImage = loadRightImage(lOLeftImage);
    private ArrayList<Image> lOMuImages = loadCreatureDefaultImages(2 , lOLeftImage);
    private ArrayList<Image> lOMdImages = loadCreatureDefaultImages(-2 , lOLeftImage);
    private ArrayList<Image> lOMrImages = loadCreatureDefaultImages(1 , lORightImage);
    private ArrayList<Image> lOMlImages = loadCreatureDefaultImages(-1 , lOLeftImage);

    private BufferedImage lTImageLeft = loadLeftImage("image\\level-two.png");
    private BufferedImage lTImageRight = loadRightImage(lTImageLeft);
    private ArrayList<Image> lTMuImages = loadCreatureDefaultImages(2 , lTImageLeft);
    private ArrayList<Image> lTMdImages = loadCreatureDefaultImages(-2 , lTImageLeft);
    private ArrayList<Image> lTMlImages = loadCreatureDefaultImages(-1 , lTImageLeft);
    private ArrayList<Image> lTMrImages = loadCreatureDefaultImages(1 , lTImageRight);

    private BufferedImage lFImage = loadLeftImage("image\\level-four.png");
    private ArrayList<Image> lFMu = loadLevelFourImages(2);
    private ArrayList<Image> lFMd = loadLevelFourImages(-2);
    private ArrayList<Image> lFMl = loadLevelFourImages(-1);
    private ArrayList<Image> lFMr = loadLevelFourImages(1);

    private BufferedImage playerLeftImage = loadLeftImage("image\\player-one.png");
    private BufferedImage playerRightImage = loadRightImage(playerLeftImage);
    private ArrayList<Image> playerMuImages = loadPlayerImages(2);
    private ArrayList<Image> playerMdImages = loadPlayerImages(-2);
    private ArrayList<Image> playerMrImages = loadPlayerImages(1);
    private ArrayList<Image> playerMlImages = loadPlayerImages(-1);
    private Image steadyImage = playerLeftImage.getSubimage(0, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH);
    private BufferedImage bombImage = loadLeftImage("image\\angry-bomb.png");
    private ArrayList<Image> bombImages = loadBombImages();
    private int bombImagesIndex = 0;
    private int bombScale = GameCell.getDimension() * 3 / 5;
    private int bombChangePicDelay = 20;



    private static Image stonedImage = loadStonedImage();
    private static Image walledImage = loadWalledImage();
    private static Image emptyImage = loadEmptyImage();

    public GameRenderer(GameBoard gameBoard, Point panelDimensions){
        this.panelDimensions = panelDimensions;
        this.gameBoardDimensions = new Point(gameBoard.getMaxWidth(), gameBoard.getMaxHeight());
        this.gameBoard = gameBoard;
        this.init(gameBoard);

    }

    public GameRenderer(ClientGameBoard gameBoard , Point panelDimensions , int ownerCode){
        this.ownerCode = ownerCode;
        this.panelDimensions = panelDimensions;
        this.gameBoardDimensions = new Point(gameBoard.getMaxWidth(), gameBoard.getMaxHeight());
        this.gameBoard = gameBoard;
        this.init(gameBoard);
    }

    public void setLevel(){
        this.init(gameBoard);
        playerRenderingDeltaY = 0;
        playerRenderingDeltaX = 0;
    }

    public void setLevel(Graphics g , Dimension screenSize){
        g.setColor(Color.WHITE);
        g.fillRect(0 , 0 , screenSize.width , screenSize.height);
        this.init(gameBoard);
    }

    private void init(GameBoard gameBoard){
        gameCells = new ArrayList<>();
        players = new ArrayList<>();
 //       playersPictureIndex = new ArrayList<>();
        creatures = new ArrayList<>();
        bombs = new ArrayList<>();
        powerUps = new ArrayList<>();
        explodingCells = new ArrayList<>();
        door = gameBoard.getDoor();
        players = gameBoard.getPlayers();
        playersPicIndex = 0;
//        for(int i = 0 ; i < ){
//            playersPictureIndex.add(0);
//        }
        this.gameCellDimension = GameCell.getDimension();
        this.bombs = gameBoard.getBombs();

        GameCell[][] cells = gameBoard.getCells();
        int max = gameBoardDimensions.getX() / gameCellDimension, may = gameBoardDimensions.getY() / gameCellDimension;
        for(int i = 0 ; i < max ; i++){
            for(int j = 0 ; j < may ; j++){
                this.gameCells.add(cells[i][j]);
            }
        }

        this.explodingCells = gameBoard.getExplodingCells();

        this.powerUps = gameBoard.getAvailablePowerUps();

        creatures = gameBoard.getCreatures();
//        for(Creature creature : gBCreatures){
//            creaturesAnime.put(creature , 0);
//        }

    }



    private BufferedImage loadLeftImage(String src){
        try{
            return ImageIO.read(new File(src));
        }catch(IOException exception){
            exception.printStackTrace();
        }
        return null;
    }

    private BufferedImage loadRightImage(BufferedImage image){
        AffineTransform tx = AffineTransform.getScaleInstance(-1, 1);
        tx.translate(-image.getWidth(null), 0);
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        image = op.filter(image, null);
        return image;
    }


    private ArrayList<Image> loadPlayerImages(int direction){

        ArrayList<Image> images = new ArrayList<>();
        if(direction == 2) {
            images.add(playerLeftImage.getSubimage(0, 100, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(200, 100, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(100, 100, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(300, 100, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }

        if(direction == -2){
            images.add(playerLeftImage.getSubimage(0, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(200, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(100, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(300, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }

        if(direction == -1){
            images.add(playerLeftImage.getSubimage(0, 0, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(300, 0, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(200, 0, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerLeftImage.getSubimage(100, 0, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));

        }

        if(direction == 1){
            images.add(playerRightImage.getSubimage(500, 0 , 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerRightImage.getSubimage(200, 0 , 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerRightImage.getSubimage(300, 0 , 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(playerRightImage.getSubimage(400, 0 , 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }
        return images;
    }

    private ArrayList<Image> loadCreatureDefaultImages(int direction , BufferedImage image){
        ArrayList<Image> images = new ArrayList<>();
        if(direction == 2) {
            images.add(image.getSubimage(200, 0, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(image.getSubimage(100, 0, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }

        if(direction == -2){
            images.add(image.getSubimage(200, 400, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(image.getSubimage(100, 400, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }

        if(direction == -1){
            images.add(image.getSubimage(200, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(image.getSubimage(100, 200, 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }

        if(direction == 1){
            images.add(image.getSubimage(200, 200 , 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(image.getSubimage(300, 200 , 100, 100).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }

        return images;
    }

    private ArrayList<Image> loadLevelFourImages(int direction){
        ArrayList<Image> images = new ArrayList<>();
        if(direction == -2){
            images.add(lFImage.getSubimage(0, 0 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(32, 0 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(64, 0 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(96, 0 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }
        else if(direction == 1) {
            images.add(lFImage.getSubimage(0, 32, 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(32, 32, 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(64, 32 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(96, 32 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }
        else if(direction == 2){
            images.add(lFImage.getSubimage(0, 64 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(32, 64 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(64, 64 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(96, 64 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
        }
        else if(direction == -1){
            images.add(lFImage.getSubimage(0, 96 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(32, 96 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(64, 96 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));
            images.add(lFImage.getSubimage(96, 96 , 32, 32).getScaledInstance(playerScale, playerScale, Image.SCALE_SMOOTH));

        }
        return images;
    }

    private ArrayList<Image> loadBombImages(){
        ArrayList<Image> images = new ArrayList<>();
        images.add(bombImage.getSubimage(100, 0 , 100, 100).getScaledInstance(50 , 50 , Image.SCALE_SMOOTH));

        images.add(bombImage.getSubimage(200, 0 , 100, 100).getScaledInstance(50 , 50 , Image.SCALE_SMOOTH));
        images.add(bombImage.getSubimage(300, 100 , 80, 100).getScaledInstance(50 , 50 , Image.SCALE_SMOOTH));
        images.add(bombImage.getSubimage(0, 200 , 100, 100).getScaledInstance(50 , 50 , Image.SCALE_SMOOTH));
        images.add(bombImage.getSubimage(100, 200 , 100, 100).getScaledInstance(50 , 50 , Image.SCALE_SMOOTH));

        images.add(bombImage.getSubimage(300, 200 , 80, 100).getScaledInstance(30 , 30 , Image.SCALE_SMOOTH));
        images.add(bombImage.getSubimage(0, 300 , 100, 70).getScaledInstance(30 , 30 , Image.SCALE_SMOOTH));
        images.add(bombImage.getSubimage(100, 300 , 100, 70).getScaledInstance(30 , 30 , Image.SCALE_SMOOTH));

        return images;
    }

    private static Image loadStonedImage(){
        try{
            BufferedImage handleImage = ImageIO.read(new File("Image\\wallAlternative.jpg"));
            return handleImage.getScaledInstance(cellsX, cellsY, Image.SCALE_SMOOTH);
        }catch(IOException exception){
            exception.printStackTrace();
        }
        return null;
    }

    private static Image loadWalledImage(){
        try{
            BufferedImage handleImage = ImageIO.read(new File("Image\\stone.jpg"));
            return handleImage.getScaledInstance(cellsX, cellsY, Image.SCALE_SMOOTH);
        }catch(IOException exception){
            exception.printStackTrace();
        }
        return null;
    }
    private static Image loadEmptyImage(){
        try{
            BufferedImage handleImage = ImageIO.read(new File("Image\\grassAlt4.jpg"));
            return handleImage.getScaledInstance(cellsX, cellsY, Image.SCALE_SMOOTH);
        }catch(IOException exception){
            exception.printStackTrace();
        }
        return null;

    }

//    public static void setDoor(Door door1){
//        door = door1;
//    }

    public void renderContents(Graphics g){
        this.renderCells(g);
        this.renderExplosion(g);
        this.renderDoor(g);
        this.renderPowerUps(g);
        this.renderBombs(g);
        this.renderPlayers(g);
        this.renderCreatures(g);


    }

    private void renderCells(Graphics g){
        for(int i = 0 ; i < gameCells.size() ; i++) {
            int renderingX = gameCells.get(i).getRenderX() - playerRenderingDeltaX;
            int renderingY = gameCells.get(i).getRenderY() - playerRenderingDeltaY;
            if(renderingX >= -gameCellDimension && renderingY >= -gameCellDimension
                    && renderingX <= screenSize.width && renderingY <= screenSize.height) {
                if (gameCells.get(i).getState() == CellState.EMPTY) {
                    g.drawImage(emptyImage, renderingX, renderingY, null);
                    continue;
                }
                if (gameCells.get(i).getState() == CellState.WALLED) {
                    g.drawImage(walledImage, renderingX, renderingY, null);
                    continue;
                }
                if (gameCells.get(i).getState() == CellState.STONED) {
                    g.drawImage(stonedImage, renderingX, renderingY, null);
                }

            }

        }
    }

    private void renderExplosion(Graphics g){
        g.setColor(Color.RED);
        ((Graphics2D)g).setStroke(new BasicStroke(6));
        for( int i = 0 ; i < explodingCells.size() ; i++){
            if(!explodingCells.get(i).getExploding())
                continue;

            g.drawLine(explodingCells.get(i).getRenderX() - playerRenderingDeltaX , explodingCells.get(i).getRenderY() - playerRenderingDeltaY + gameCellDimension / 2, explodingCells.get(i).getRenderX() + gameCellDimension - playerRenderingDeltaX, explodingCells.get(i).getRenderY() + gameCellDimension / 2 - playerRenderingDeltaY);

        }
    }

    public static int getPlayerDimension(){
        return playerScale;
    }

    private void renderPlayers(Graphics g){
        playersPicIndex++;
//        int playerRenderingX = players.get(ownerCode).getX();
//        int playerRenderingY = players.get(ownerCode).getY();
//        if( players.get(ownerCode).getX() >= panelDimensions.getX() / 2 && gameBoardDimensions.getX() - players.get(ownerCode).getX() >= panelDimensions.getX() / 2){
//            playerRenderingX = panelDimensions.getX() / 2;
//            playerRenderingDeltaX = players.get(ownerCode).getX() - playerRenderingX;
//        }
//        if(gameBoardDimensions.getX() - players.get(ownerCode).getX() < panelDimensions.getX() / 2){
//            playerRenderingX = players.get(ownerCode).getX() - playerRenderingDeltaX;
//        }
//        if( players.get(ownerCode).getY() >= panelDimensions.getY() / 2 && gameBoardDimensions.getY() -  players.get(ownerCode).getY()>= panelDimensions.getY() /2){
//            playerRenderingY = panelDimensions.getY() / 2;
//            playerRenderingDeltaY = players.get(ownerCode).getY() - playerRenderingY;
//        }
//        if(gameBoardDimensions.getY() - players.get(ownerCode).getY() < panelDimensions.getY() / 2){
//            playerRenderingY = players.get(ownerCode).getY() - playerRenderingDeltaY;
//        }

        for( int i = 0 ; i < players.size() ; i++){

            if(players.get(i).getMu()){
                g.drawImage(playerMuImages.get(((playersPicIndex + 1)/ changePlayerPicDelay) % 4), players.get(i).getX() - playerRenderingDeltaX , players.get(i).getY() - playerRenderingDeltaY , null);
            }
            else if(players.get(i).getMd()){
                g.drawImage(playerMdImages.get(((playersPicIndex + 1)/ changePlayerPicDelay) % 4), players.get(i).getX() - playerRenderingDeltaX , players.get(i).getY() - playerRenderingDeltaY , null);
            }
            else if(players.get(i).getMr()){
                g.drawImage(playerMrImages.get(((playersPicIndex + 1)/ changePlayerPicDelay) % 4), players.get(i).getX() - playerRenderingDeltaX , players.get(i).getY() - playerRenderingDeltaY , null);
            }
            else if(players.get(i).getMl()){
                g.drawImage(playerMlImages.get(((playersPicIndex + 1)/ changePlayerPicDelay) % 4), players.get(i).getX() - playerRenderingDeltaX , players.get(i).getY() - playerRenderingDeltaY , null);
            }

            else{
                g.drawImage(steadyImage,players.get(i).getX() - playerRenderingDeltaX , players.get(i).getY() - playerRenderingDeltaY , null);
                //playersPicIndex--;
            }

            }
            if(playersPicIndex >= 4 * changePlayerPicDelay){
                playersPicIndex = 0;

            }
    }

    private void renderCreatureImage(Graphics g , ArrayList<Image> images ,int imagesIndex, int index , int imagesCycle){
        g.drawImage(images.get(((imagesIndex - 1 + 4 * index) /(changeCreatureImageDefaultDelay + index)) % imagesCycle) , creatures.get(index).getX() - playerRenderingDeltaX , creatures.get(index).getY() - playerRenderingDeltaY , null);
    }

    private void creatureRenderDecider(Graphics g , int imagesIndex, int index , ArrayList<Image> muImages , ArrayList<Image> mdImages , ArrayList<Image> mlImages , ArrayList<Image> mrImages , int imagesCycle){
        if(creatures.get(index).getMu()){
            renderCreatureImage(g , muImages , imagesIndex , index , imagesCycle);
        }
        else if(creatures.get(index).getMd()){
            renderCreatureImage(g , mdImages ,imagesIndex , index , imagesCycle);
        }
        else if(creatures.get(index).getMl()){
            renderCreatureImage(g , mlImages , imagesIndex , index , imagesCycle);
        }
        else{
            renderCreatureImage(g, mrImages , imagesIndex , index , imagesCycle);

        }


}

    private void renderCreatures(Graphics g){
        defaultCreaturesImagesIndex++;
        levelFourImagesIndex++;
        // pictures of each creatures last differently: changeLOPicDefaultDelay + 2 * i
        for(int i = 0 ; i < creatures.size() ; i++){
            if(creatures.get(i) instanceof LevelOne){
                creatureRenderDecider(g , defaultCreaturesImagesIndex , i , lOMuImages , lOMdImages , lOMlImages , lOMrImages , 2);
            }
            else if(creatures.get(i) instanceof LevelTwo){
                creatureRenderDecider(g , defaultCreaturesImagesIndex , i , lTMuImages , lTMdImages , lTMlImages , lTMrImages , 2);

            }
            else if(creatures.get(i) instanceof LevelThree){
                g.setColor(Color.ORANGE);
                g.fillOval(creatures.get(i).getX() - playerRenderingDeltaX, creatures.get(i).getY() - playerRenderingDeltaY, creaturesScale , creaturesScale );
            }
            else{
               creatureRenderDecider(g, levelFourImagesIndex , i  , lFMu , lFMd , lFMl , lFMr , 4);
            }

        }
        if(defaultCreaturesImagesIndex >= 2 * (changeCreatureImageDefaultDelay)){
            defaultCreaturesImagesIndex = 0;
        }

        if(levelFourImagesIndex >= 4 * (changeLevelFourPicDefaultDelay)){
            levelFourImagesIndex = 0;
        }

    }

    private void renderBombs(Graphics g){
        bombImagesIndex++;
        for(Bomb bomb : bombs) {
//            if(bombs.get(i).getTimeLeft() <= 4940 && bombs.get(i).getTimeLeft() >= 120 ){
//                g.drawImage(bombImages.get( ((i + bombImagesIndex) / bombChangePicDelay) % 4 + 1 ) , gameCellDimension , bombs.get(i).getY() * gameCellDimension , null);
//            }
//            else if(bombs.get(i).getTimeLeft() > 4940){
//                g.drawImage(bombImages.get(0) , bombs.get(i).getX() * gameCellDimension , bombs.get(i).getY() * gameCellDimension , null);
//            }
//            else{
//                g.drawImage(bombImages.get( ((i + bombImagesIndex) / bombChangePicDelay) % 3 + 5 ) , gameCellDimension , bombs.get(i).getY() * gameCellDimension , null);
//            }
                    if( bomb.numberOfPastSteps == 5) {
                if (bomb.increasing) {
                   bomb.setRadius(bomb.getRadius() + 1);
                  if (bomb.getRadius() >= GameCell.getDimension() * 3 / 5) {
                        bomb.increasing = false;
                    }
                } else {
                 bomb.setRadius(bomb.getRadius() - 1);
                   if (bomb.getRadius() <= bomb.getInitialRadius()) {
                      bomb.increasing = true;
                   }
                }
                bomb.numberOfPastSteps = 0;
        }
        bomb.numberOfPastSteps++;
        g.setColor(Color.black);
        g.fillOval(bomb.getX() * gameCellDimension+ gameCellDimension / 4 - playerRenderingDeltaX
                , bomb.getY() * gameCellDimension + gameCellDimension / 4 - playerRenderingDeltaY , bomb.getRadius() , bomb.getRadius());
        }
    }

    private void renderPowerUps(Graphics g){
        for( int i = 0 ; i < powerUps.size() ; i++){
            g.setColor(Color.PINK);
            g.fillRect(powerUps.get(i).getX() - playerRenderingDeltaX, powerUps.get(i).getY() - playerRenderingDeltaY , gameCellDimension, gameCellDimension);
        }
    }

    private void renderDoor(Graphics g){
        if(gameBoard.isDoorFound()){
            g.setColor(new Color(52, 16, 16));
            g.fillRect(door.getX() - playerRenderingDeltaX, door.getY() - playerRenderingDeltaY , gameCellDimension, gameCellDimension);
        }
    }


}

