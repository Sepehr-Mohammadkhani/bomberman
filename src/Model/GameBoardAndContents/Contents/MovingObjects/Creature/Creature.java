package Model.GameBoardAndContents.Contents.MovingObjects.Creature;

        import Model.GameBoardAndContents.Contents.Cell.GameCell;
        import Model.GameBoardAndContents.Contents.MovingObjects.MovingObject;
        import Model.GameBoardAndContents.GameBoard;
        import Model.Utilities.Point;

        import java.io.PrintStream;
        import java.util.Random;
        import java.util.Scanner;

public abstract class Creature extends MovingObject {
   // public int enterLevel;
    private static int scale = GameCell.getDimension() - 1;
    protected int numberOfSteps = 0;

    protected static Random random = new Random();



    protected Creature(Point location, int cellDimensionToSpeedRatio){
        super(location, scale, cellDimensionToSpeedRatio);
    }

    public abstract int getEntryLevel();


    protected static int boolToInt(boolean b){
        return b ? 1 : 0;
    }

    protected void chooseDirectionRandomly(int upWeight, int downWeight, int leftWeight, int rightWeight){
        Random random = new Random();
        stopMoving();
        int weightSum = upWeight + downWeight + leftWeight + rightWeight;
        int directionChooser = random.nextInt(weightSum);
        int lowerBound = 0;
        if( directionChooser >= lowerBound && directionChooser < upWeight){
            setMu(true);
            return;
        }
        lowerBound += upWeight;

        if(directionChooser >= lowerBound && directionChooser < lowerBound + downWeight){
            setMd(true);
            return;
        }
        lowerBound += downWeight;

        if(directionChooser >= lowerBound && directionChooser < lowerBound + leftWeight){
            setMl(true);
            return;
        }
        lowerBound += leftWeight;

        if(directionChooser >= lowerBound && directionChooser < lowerBound + rightWeight){
            setMr(true);
        }

    }
    public abstract int getLevel();

    protected void chooseDirWithOppositesChance(int oppositeDirsChance){
        int upWeight = 1 - boolToInt(getMu()) + oppositeDirsChance * boolToInt(getMd());
        int downWeight = 1 - boolToInt(getMd()) + oppositeDirsChance * boolToInt(getMu());
        int leftWeight = 1 - boolToInt(getMl()) + oppositeDirsChance * boolToInt(getMr());
        int rightWeight = 1 - boolToInt(getMr()) + oppositeDirsChance * boolToInt(getMl());

        chooseDirectionRandomly(upWeight, downWeight, leftWeight, rightWeight);
    }

    protected void chooseDirWithDirChance(int dirChance){
        int upWeight = 1 - boolToInt(getMd()) + dirChance * boolToInt(getMu());
        int downWeight = 1 - boolToInt(getMu()) + dirChance * boolToInt(getMd());
        int leftWeight = 1 - boolToInt(getMr()) + dirChance * boolToInt(getMl());
        int rightWeight = 1 - boolToInt(getMl()) + dirChance * boolToInt(getMr());

        chooseDirectionRandomly(upWeight, downWeight, leftWeight, rightWeight);
    }
    public int getKillPoints(){
        return 100;
    }

    public void doActions(Scanner scanner){
        switch (scanner.nextInt()){
            case 0 : mu = scanner.nextBoolean();break;
            case 1 : md = scanner.nextBoolean();break;
            case 2 : ml = scanner.nextBoolean();break;
            case 3 : mr = scanner.nextBoolean();break;
        }
    }

    public void load(Scanner scanner){
        mu = scanner.nextBoolean();
        md = scanner.nextBoolean();
        ml = scanner.nextBoolean();
        mr = scanner.nextBoolean();
    }

    public void save(PrintStream printer){
        printer.println("Creature" + '\n' + getLevel());
        location.save(printer);
        printer.println(mu);
        printer.println(md);
        printer.println(ml);
        printer.println(mr);
    }

}
