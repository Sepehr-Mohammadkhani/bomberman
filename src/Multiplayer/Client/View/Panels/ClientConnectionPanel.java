package Multiplayer.Client.View.Panels;

import Multiplayer.Client.ClientThread;
import Multiplayer.Client.View.ClientFrame;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.*;
import java.nio.ByteBuffer;

public class ClientConnectionPanel extends JPanel {
    private int clientCode;
    private JFrame frame;
    private JScrollPane ipScrollablePanel = null;
    private String selectedIp = "";

    public ClientConnectionPanel(ClientFrame frame) {
        this.frame = frame;
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));


        // must see all servers that are running in a certain interval
        JPanel portPanel = new JPanel();
        portPanel.setLayout(new BoxLayout(portPanel, BoxLayout.LINE_AXIS));
        JLabel portLabel = new JLabel("Port: ");
        portPanel.add(portLabel);
        JTextField portField = new JTextField();
        portPanel.add(portField);
        this.add(portPanel);

        JPanel ipPanel = new JPanel();
        ipPanel.setLayout(new BoxLayout(ipPanel, BoxLayout.LINE_AXIS));
        JLabel ipIntervalLabel = new JLabel("<html><font size = 5><p align = center>IP Interval: </font></p><br><font size = 2>(Enter Like : 122.32.9.2 , 122.32.9.12)</font></html>");
        ipPanel.add(ipIntervalLabel);
        JTextField ipInterval = new JTextField();
        ipPanel.add(ipInterval);
        this.add(ipPanel);

        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.LINE_AXIS));
        JButton checkIPs = new JButton("Show valid servers");
        checkIPs.addActionListener(e -> {
            if (ipScrollablePanel != null) {
                resultPanel.remove(ipScrollablePanel);
            }
            String[] listeners = new String[0];
            String[] bounds = ipInterval.getText().split(" , ");
            int lower = 0, upper = 0;
            try {
                InetAddress ip1 = InetAddress.getByName(bounds[0]);
                lower = ByteBuffer.wrap(ip1.getAddress()).getInt();
                InetAddress ip2 = InetAddress.getByName(bounds[1]);
                upper = ByteBuffer.wrap(ip2.getAddress()).getInt();
            } catch (UnknownHostException e1) {
                System.out.println("lower or upper bound for ip is not valid");
                e1.printStackTrace();
            }
            System.out.println(lower + " , " + upper);

            for (int i = lower; i <= upper; i++) {
                try {
                    InetAddress inet = InetAddress.getByName(String.valueOf(i));
                    String ip = inet.getHostAddress();
                    if (checkIPValidation(ip, Integer.parseInt(portField.getText()))) {
                        String[] handle = new String[listeners.length + 1];
                        handle[listeners.length] = ip;
                        System.arraycopy(listeners, 0, handle, 0, listeners.length);
                        listeners = handle;
                    }
                } catch (UnknownHostException exception) {
                    System.out.println(i + " isn't available");
                }
            }

            JList<String> ips = new JList<>(listeners);
            ips.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            ips.addListSelectionListener(sl ->{
                if(!ips.getValueIsAdjusting()){
                    selectedIp = ips.getSelectedValue();
                }
            });
            ipScrollablePanel = new JScrollPane(ips);
            resultPanel.add(ipScrollablePanel);
            resultPanel.revalidate();
            ClientConnectionPanel.this.revalidate();

        });
        resultPanel.add(checkIPs);
        this.add(resultPanel);

        JPanel connectionPanel = new JPanel();
        connectionPanel.setLayout(new BoxLayout(connectionPanel, BoxLayout.LINE_AXIS));
        JLabel ipToConnectLabel = new JLabel("IP to Connect");
        connectionPanel.add(ipToConnectLabel);
        JTextField ipToConnectField = new JTextField();
        connectionPanel.add(ipToConnectField);
        this.add(connectionPanel);

        JButton connectButton = new JButton("Connect");
        connectButton.addActionListener(e -> {
            String ipToConnect = "";
            if(!selectedIp.equals(""))
                ipToConnect = selectedIp;
            if(!ipToConnectField.getText().equals(""))
                ipToConnect = ipToConnectField.getText();

            ClientThread clientThread = new ClientThread(ipToConnect, Integer.parseInt(portField.getText()));
            if(!clientThread.isConnected()) {
                JOptionPane.showMessageDialog(this , "Could not establish connection \n Check server IP and port" , "Connection Error" , JOptionPane.ERROR_MESSAGE);
                return;
            }
            ClientRequestsPanel requestsPanel = new ClientRequestsPanel(clientThread, frame);
            frame.remove(ClientConnectionPanel.this);
            frame.add(requestsPanel, BorderLayout.CENTER);
            frame.setVisible(true);
            ClientConnectionPanel.this.setVisible(false);
            clientThread.start();
        });

        this.add(connectButton);

        this.setVisible(true);
        this.setFocusable(true);
    }

    private boolean checkIPValidation(String IP, int port) {
        boolean validation = false;
        try (Socket checkSocket = new Socket()) {
            checkSocket.connect(new InetSocketAddress(IP, port), 1000);
            InputStream input = checkSocket.getInputStream();
            if (input.read() == 250) {
                System.out.println(IP + ": is available");
                validation = true;
            }
        } catch (IOException e2) {
            System.out.println(IP + ": caused exception");
            e2.printStackTrace();
        }
        return validation;
    }
}