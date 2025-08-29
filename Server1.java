
import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import javax.swing.border.EmptyBorder;

// Main launcher class
public class Server1 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Start server first
            new Thread(() -> {
                new Server();
            }).start();
            
            // Wait for server to initialize, then start client
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            new Thread(() -> {
                new Client();
            }).start();
        });
    }
}

// Server class - based on your original code structure
class Server extends JFrame implements ActionListener {
    JTextField text1;
    JPanel a1;
    JButton send;
    static Box vertical = Box.createVerticalBox();
    
    // Socket components
    static ServerSocket skt;
    static Socket s;
    static DataInputStream din;
    static DataOutputStream dout;
    
    Server() {
        setLayout(null);
        
        // Header panel - using your original styling
        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7, 94, 84)); // Fixed color values
        p1.setBounds(0, 0, 450, 70);
        p1.setLayout(null);
        add(p1);
        
        // Back button - using text instead of image for compatibility
        JLabel back = new JLabel("←");
        back.setBounds(5, 20, 25, 25);
        back.setForeground(Color.WHITE);
        back.setFont(new Font("SAN_SERIF", Font.BOLD, 20));
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p1.add(back);
        
        back.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent ae) {
                System.exit(0);
            }
        });
        
        // Profile picture - using emoji instead of image for compatibility
        JLabel profile = new JLabel("👨‍💻");
        profile.setBounds(40, 10, 50, 50);
        profile.setFont(new Font("SAN_SERIF", Font.PLAIN, 25));
        profile.setForeground(Color.WHITE);
        p1.add(profile);
        
        // Name label
        JLabel name = new JLabel("Server");
        name.setBounds(110, 15, 100, 18);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("SAN_SERIF", Font.BOLD, 16));
        p1.add(name);
        
        // Status label - exactly as in your code
        JLabel status = new JLabel("Active now");
        status.setBounds(110, 35, 100, 18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SAN_SERIF", Font.BOLD, 14));
        p1.add(status);
        
        // Phone icon - using emoji
        JLabel phone = new JLabel("📞");
        phone.setBounds(360, 20, 35, 30);
        phone.setFont(new Font("SAN_SERIF", Font.PLAIN, 20));
        phone.setForeground(Color.WHITE);
        phone.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p1.add(phone);
        
        // Video icon - using emoji
        JLabel video = new JLabel("📹");
        video.setBounds(400, 20, 35, 30);
        video.setFont(new Font("SAN_SERIF", Font.PLAIN, 20));
        video.setForeground(Color.WHITE);
        video.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p1.add(video);
        
        // Chat area panel - fixed your original code
        a1 = new JPanel();
        a1.setBounds(5, 75, 430, 550); // Adjusted bounds
        a1.setBackground(Color.WHITE);
        add(a1);
        
        // Text field - using your original positioning style
        text1 = new JTextField();
        text1.setBounds(5, 635, 320, 40); // Fixed bounds
        text1.setFont(new Font("SAN_SERIF", Font.PLAIN, 16)); // Fixed font name
        text1.setBackground(Color.WHITE);
        add(text1);
        
        // Send button - exactly as in your code with fixes
        send = new JButton("Send");
        send.setBounds(330, 635, 100, 40); // Fixed bounds
        send.setBackground(new Color(7, 94, 84));
        send.setForeground(Color.WHITE);
        send.setFont(new Font("SAN_SERIF", Font.PLAIN, 16)); // Fixed font name
        send.addActionListener(this);
        send.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        add(send);
        
        // Enter key listener
        text1.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        // Window settings - exactly as in your code
        setSize(450, 700);
        setLocation(200, 50); // Changed location for better viewing
        getContentPane().setBackground(Color.WHITE);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Initialize server socket
        initializeServer();
    }
    
    private void initializeServer() {
        try {
            skt = new ServerSocket(6001);
            System.out.println("Server started. Waiting for client...");
            s = skt.accept();
            System.out.println("Client connected!");
            
            din = new DataInputStream(s.getInputStream());
            dout = new DataOutputStream(s.getOutputStream());
            
            // Start receiving messages
            new Thread(this::receiveMessages).start();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void receiveMessages() {
        while (true) {
            try {
                String msg = din.readUTF();
                SwingUtilities.invokeLater(() -> {
                    JPanel panel = formatLabel(msg, false);
                    JPanel left = new JPanel(new BorderLayout());
                    left.add(panel, BorderLayout.LINE_START);
                    vertical.add(left);
                    vertical.add(Box.createVerticalStrut(15));
                    
                    a1.setLayout(new BorderLayout());
                    a1.add(vertical, BorderLayout.PAGE_START);
                    
                    repaint();
                    invalidate();
                    validate();
                });
            } catch (Exception e) {
                break;
            }
        }
    }
    
    private void sendMessage() {
        try {
            String out = text1.getText().trim();
            if (!out.isEmpty()) {
                dout.writeUTF(out);
                text1.setText("");
                
                JPanel p2 = formatLabel(out, true);
                JPanel right = new JPanel(new BorderLayout());
                right.add(p2, BorderLayout.LINE_END);
                vertical.add(right);
                vertical.add(Box.createVerticalStrut(15));
                
                a1.setLayout(new BorderLayout());
                a1.add(vertical, BorderLayout.PAGE_START);
                
                repaint();
                invalidate();
                validate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == send) {
            sendMessage();
        }
    }
    
    public static JPanel formatLabel(String out, boolean isSent) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel output = new JLabel("<html><p style=\"width: 150px\">" + out + "</p></html>");
        output.setFont(new Font("Tahoma", Font.PLAIN, 16));
        output.setBackground(isSent ? new Color(37, 211, 102) : new Color(230, 230, 230));
        output.setOpaque(true);
        output.setBorder(new EmptyBorder(15, 15, 15, 50));
        
        panel.add(output);
        
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        JLabel time = new JLabel(sdf.format(cal.getTime()));
        time.setHorizontalAlignment(isSent ? JLabel.RIGHT : JLabel.LEFT);
        panel.add(time);
        
        return panel;
    }
}

// Client class - similar structure to Server
class Client extends JFrame implements ActionListener {
    JTextField text1;
    JPanel a1;
    JButton send;
    static Box vertical = Box.createVerticalBox();
    
    // Socket components
    static Socket s;
    static DataInputStream din;
    static DataOutputStream dout;
    
    Client() {
        setLayout(null);
        
        // Header panel
        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7, 94, 84));
        p1.setBounds(0, 0, 450, 70);
        p1.setLayout(null);
        add(p1);
        
        // Back button
        JLabel back = new JLabel("←");
        back.setBounds(5, 20, 25, 25);
        back.setForeground(Color.WHITE);
        back.setFont(new Font("SAN_SERIF", Font.BOLD, 20));
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p1.add(back);
        
        back.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent ae) {
                System.exit(0);
            }
        });
        
        // Profile picture
        JLabel profile = new JLabel("👩‍💻");
        profile.setBounds(40, 10, 50, 50);
        profile.setFont(new Font("SAN_SERIF", Font.PLAIN, 25));
        profile.setForeground(Color.WHITE);
        p1.add(profile);
        
        // Name label
        JLabel name = new JLabel("Client");
        name.setBounds(110, 15, 100, 18);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("SAN_SERIF", Font.BOLD, 16));
        p1.add(name);
        
        // Status label
        JLabel status = new JLabel("Active now");
        status.setBounds(110, 35, 100, 18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SAN_SERIF", Font.BOLD, 14));
        p1.add(status);
        
        // Phone and video icons
        JLabel phone = new JLabel("📞");
        phone.setBounds(360, 20, 35, 30);
        phone.setFont(new Font("SAN_SERIF", Font.PLAIN, 20));
        phone.setForeground(Color.WHITE);
        phone.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p1.add(phone);
        
        JLabel video = new JLabel("📹");
        video.setBounds(400, 20, 35, 30);
        video.setFont(new Font("SAN_SERIF", Font.PLAIN, 20));
        video.setForeground(Color.WHITE);
        video.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p1.add(video);
        
        // Chat area
        a1 = new JPanel();
        a1.setBounds(5, 75, 430, 550);
        a1.setBackground(Color.WHITE);
        add(a1);
        
        // Text field
        text1 = new JTextField();
        text1.setBounds(5, 635, 320, 40);
        text1.setFont(new Font("SAN_SERIF", Font.PLAIN, 16));
        text1.setBackground(Color.WHITE);
        add(text1);
        
        // Send button
        send = new JButton("Send");
        send.setBounds(330, 635, 100, 40);
        send.setBackground(new Color(7, 94, 84));
        send.setForeground(Color.WHITE);
        send.setFont(new Font("SAN_SERIF", Font.PLAIN, 16));
        send.addActionListener(this);
        send.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        add(send);
        
        // Enter key listener
        text1.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        // Window settings
        setSize(450, 700);
        setLocation(700, 50);
        getContentPane().setBackground(Color.WHITE);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Initialize client connection
        initializeClient();
    }
    
    private void initializeClient() {
        try {
            s = new Socket("127.0.0.1", 6001);
            System.out.println("Connected to server!");
            
            din = new DataInputStream(s.getInputStream());
            dout = new DataOutputStream(s.getOutputStream());
            
            // Start receiving messages
            new Thread(this::receiveMessages).start();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void receiveMessages() {
        while (true) {
            try {
                String msg = din.readUTF();
                SwingUtilities.invokeLater(() -> {
                    JPanel panel = Server.formatLabel(msg, false);
                    JPanel left = new JPanel(new BorderLayout());
                    left.add(panel, BorderLayout.LINE_START);
                    vertical.add(left);
                    vertical.add(Box.createVerticalStrut(15));
                    
                    a1.setLayout(new BorderLayout());
                    a1.add(vertical, BorderLayout.PAGE_START);
                    
                    repaint();
                    invalidate();
                    validate();
                });
            } catch (Exception e) {
                break;
            }
        }
    }
    
    private void sendMessage() {
        try {
            String out = text1.getText().trim();
            if (!out.isEmpty()) {
                dout.writeUTF(out);
                text1.setText("");
                
                JPanel p2 = Server.formatLabel(out, true);
                JPanel right = new JPanel(new BorderLayout());
                right.add(p2, BorderLayout.LINE_END);
                vertical.add(right);
                vertical.add(Box.createVerticalStrut(15));
                
                a1.setLayout(new BorderLayout());
                a1.add(vertical, BorderLayout.PAGE_START);
                
                repaint();
                invalidate();
                validate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == send) {
            sendMessage();
        }
    }
}