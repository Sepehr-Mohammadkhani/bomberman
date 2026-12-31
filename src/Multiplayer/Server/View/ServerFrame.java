package Multiplayer.Server.View;

import Multiplayer.Server.ListenerThread;
import Multiplayer.Server.ServerThread;

import javax.swing.*;
import java.net.MalformedURLException;
import java.net.URL;

public class ServerFrame extends JFrame {
    public ServerFrame(int port){

        JButton addCreature = new JButton("Add Creature"){{
            addActionListener(actionListener -> {
                JFileChooser creatureChooser = new JFileChooser();

                int a = creatureChooser.showOpenDialog(this);
                if(a == JFileChooser.APPROVE_OPTION){
                    try {
                        URL url = creatureChooser.getSelectedFile().getParentFile().toURI().toURL();
                        String name  = creatureChooser.getSelectedFile().getName().split("\\.")[0];
                        System.out.println(name);
                        ServerThread.addCreature(url , name);

                    } catch (MalformedURLException e) {
                        e.printStackTrace();
                    }
                }

            });
        }};

        this.add(addCreature);

        ListenerThread listenerThread = new ListenerThread(port);
        listenerThread.start();
        this.setVisible(true);

    }
}
