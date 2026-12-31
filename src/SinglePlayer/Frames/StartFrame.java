package SinglePlayer.Frames;

import Model.GameBoardAndContents.GameBoard;
import Model.Utilities.Point;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Scanner;

public class StartFrame extends JFrame{
    private File loadingFile;
    public StartFrame(){
        this.setBounds(300, 100 , 200 ,400);
        this.setLayout(new FlowLayout());
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JButton loadButton = new JButton("continue");
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.showOpenDialog(StartFrame.this);
                try(Scanner scanner = new Scanner(chooser.getSelectedFile())){
                    GameBoard gameBoard = new GameBoard(new Point(scanner));
                    GameFrame frame = new GameFrame(gameBoard);
                    frame.load(scanner);
                    StartFrame.this.setVisible(false);
                }catch(Exception exception){
                    System.out.println("Exception in selecting file to continue");
                    exception.printStackTrace();
                }


            }
        });
        JLabel xLabel = new JLabel("X: ");
        JLabel yLabel = new JLabel("Y: ");


        JTextField x = new JTextField();
        JTextField y = new JTextField();

        x.setSize(new Dimension(40 , 20));
        x.setPreferredSize(new Dimension(40 , 20));
        x.setMaximumSize(new Dimension(40 , 20));

        y.setSize(new Dimension(40 , 20));
        y.setPreferredSize(new Dimension(40 , 20));
        y.setMaximumSize(new Dimension(40 , 20));

        add(xLabel);
        add(x);
        add(yLabel);
        add(y);

        JButton startButton = new JButton("new game");
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                GameBoard gameBoard = new GameBoard(new Point( Integer.parseInt(x.getText()),Integer.parseInt(y.getText())));
                GameFrame frame = new GameFrame(gameBoard);

                StartFrame.this.setVisible(false);
            }
        });
        this.add(startButton);
        this.add(loadButton);
    }
}
