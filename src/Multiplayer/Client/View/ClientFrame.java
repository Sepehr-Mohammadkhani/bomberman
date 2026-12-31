package Multiplayer.Client.View;

import Multiplayer.Client.View.Panels.ClientConnectionPanel;

import javax.swing.*;
import java.awt.*;

public class ClientFrame extends JFrame {
    public ClientFrame(){
        this.setSize(800 , 400);
        this.add(new ClientConnectionPanel(this) , BorderLayout.CENTER);
        this.setVisible(true);
        this.setDefaultCloseOperation(3);
    }
}
