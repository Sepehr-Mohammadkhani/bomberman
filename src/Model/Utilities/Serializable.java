package Model.Utilities;

import java.io.PrintStream;
import java.util.Scanner;

public interface Serializable {
    void load(Scanner scanner);
    void save(PrintStream printer);
}
