package Model.GameBoardAndContents.Contents.Cell;

public enum CellState {
    EMPTY, STONED, WALLED;
    public static CellState getStateByName(String name){
        switch(name){
            case "EMPTY": return EMPTY;
            case "STONED": return STONED;
            case "WALLED": return WALLED;
        }
        return null;
    }
}
