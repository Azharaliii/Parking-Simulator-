import java.util.List;
import javax.swing.JOptionPane;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

class Car {
    String color;
    String num;
    Car(String color, String num) { this.color = color; this.num = num; }
    public String toString() { return "Car[" + num + ", " + color + "]"; }
}

class Node {
    Car car; Node next; Node(Car car) { this.car = car; }
    public String toString() { return "" + car; }
}

class Queue {
    private Node head;
    private Node tail;
    private final int sizeLimit;
    private int size = 0;

    Queue(int sizeLimit) { this.sizeLimit = sizeLimit; }

    boolean enqueue(Car car, List<ParkingBox> parkingLot) {
        if (size >= sizeLimit) { JOptionPane.showMessageDialog(null, "Queue is full."); return false; }
        // do duplicate checks before inserting - calling helper isCarNumberExists is expected from GUI logic
        Node n = new Node(car);
        if (isEmpty()) head = tail = n; else { tail.next = n; tail = n; }
        size++;
        // persist to DB
        DatabaseManager.addQueueCarToDB(car);
        JOptionPane.showMessageDialog(null, "Car added to queue!");
        return true;
    }
    void enqueueDB(Car car, List<ParkingBox> parkingLot) {
        Node n = new Node(car);
        if (isEmpty()) head = tail = n; else { tail.next = n; tail = n; }
        size++;
        // persist to DB
        DatabaseManager.addQueueCarToDB(car);
    }

    Car dequeue() {
        if (isEmpty()) { JOptionPane.showMessageDialog(null, "Queue empty."); return null; }
        // pop from DB as authoritative source
        Car dbcar = DatabaseManager.popQueueFromDB();
        if (dbcar != null) {
            // also pop from in-memory queue
            if (head != null) {
                head = head.next; size--; if (isEmpty()) tail = null;
                return dbcar; // return DB car to ensure consistency
            } else {
                return dbcar;
            }
        }
        // fallback to in-memory
        Car c = head.car; head = head.next; size--; if (isEmpty()) tail = null; return c;
    }

    boolean isEmpty() { return size == 0; }

    boolean containsCar(String carNum) {
        Node current = head;
        while (current != null) {
            if (current.car.num.equalsIgnoreCase(carNum)) return true;
            current = current.next;
        }
        return false;
    }

    String display() {
        if (isEmpty()) return "QUEUE EMPTY\n";
        StringBuilder sb = new StringBuilder();
        Node cur = head;
        while (cur != null) { sb.append(cur).append("\n"); cur = cur.next; }
        return sb.toString();
    }
}

class RoundedPanel extends JPanel {
    private Color backgroundColor;
    private int cornerRadius = 15;
    RoundedPanel(LayoutManager lm, Color bg) { super(lm); backgroundColor = bg; setOpaque(false); }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        super.paintComponent(g);
    }
}

public class ParkingSimulator {
    public static void main(String[] args) {
        // initialize DB
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found. Add connector JAR to classpath.");
            return;
        }

        DatabaseManager.init();

        final int PARKING_LOT_SIZE = 10;
        final int QUEUE_SIZE = 5;

        List<ParkingBox> parkingLot = DatabaseManager.loadParkingSlots(PARKING_LOT_SIZE);
        Queue carQueue = new Queue(QUEUE_SIZE);

        List<Car> persistedQueue = DatabaseManager.loadQueue();
        for (Car c : persistedQueue) {
            carQueue.enqueueDB(c, parkingLot);
        }


        // launch GUI on EDT
        SwingUtilities.invokeLater(() -> createAndShowGUI(parkingLot, carQueue));
    }

    private static void createAndShowGUI(List<ParkingBox> parkingLot, Queue carQueue) {
        JFrame frame = new JFrame("Parking Simulator — Light Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null);

        // Top gradient panel
        JPanel topGradient = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(); int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(240, 245, 250), 0, h, new Color(210, 225, 235));
                g2.setPaint(gp); g2.fillRect(0,0,w,h);
            }
        };
        topGradient.setPreferredSize(new Dimension(1000, 90));
        topGradient.setLayout(new BorderLayout());

        JLabel title = new JLabel("Parking Simulator", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setBorder(BorderFactory.createEmptyBorder(10,20,10,10));
        title.setForeground(new Color(30, 30, 60));

        JLabel subtitle = new JLabel("Control Panel", SwingConstants.RIGHT);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setBorder(BorderFactory.createEmptyBorder(10,10,10,20));
        subtitle.setForeground(new Color(80, 80, 100));

        topGradient.add(title, BorderLayout.WEST);
        topGradient.add(subtitle, BorderLayout.EAST);

        // Left control panel (rounded)
        RoundedPanel controls = new RoundedPanel(new GridLayout(8,1,10,10), new Color(245,248,250));
        controls.setPreferredSize(new Dimension(280, 0));
        controls.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JButton btnAdd = createNeonButton("Add Car to Queue", new Color(0,150,230));
        JButton btnPark = createNeonButton("Park Car from Queue", new Color(0,180,100));
        JButton btnRemove = createNeonButton("Remove Car", new Color(220,50,50));
        JButton btnViewParking = createNeonButton("View Parking Lot", new Color(255,140,0));
        JButton btnViewQueue = createNeonButton("View Queue", new Color(155,89,182));
        JButton btnStats = createNeonButton("Statistics", new Color(100,100,240));
        JButton btnClear = createNeonButton("Clear Log", new Color(120,120,120));
        JButton btnExit = createNeonButton("Exit", new Color(200,80,120));

        controls.add(btnAdd); controls.add(btnPark); controls.add(btnRemove);
        controls.add(btnViewParking); controls.add(btnViewQueue); controls.add(btnStats);
        controls.add(btnClear); controls.add(btnExit);

        // Center: parking visual area
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JPanel slotsPanel = new JPanel();
        slotsPanel.setLayout(new GridLayout(2,5,15,15));
        slotsPanel.setOpaque(false);

        // Create slot components
        List<JPanel> slotCards = new ArrayList<>();
        for (ParkingBox box : parkingLot) {
            JPanel card = createSlotCard(box);
            slotCards.add(card);
            slotsPanel.add(card);
        }

        centerPanel.add(slotsPanel, BorderLayout.CENTER);

        // Right: log / info panel
        RoundedPanel rightPanel = new RoundedPanel(new BorderLayout(), new Color(250,250,252));
        rightPanel.setPreferredSize(new Dimension(350, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JTextArea logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        rightPanel.add(logScroll, BorderLayout.CENTER);

        // Bottom status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(230,235,240));
        statusBar.setPreferredSize(new Dimension(1000, 40));
        JLabel statusLabel = new JLabel("Ready");
        statusBar.add(statusLabel);

        // Frame assemble
        frame.setLayout(new BorderLayout());
        frame.add(topGradient, BorderLayout.NORTH);
        frame.add(controls, BorderLayout.WEST);
        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(rightPanel, BorderLayout.EAST);
        frame.add(statusBar, BorderLayout.SOUTH);

        // ========== Button actions (reuse your logic) ==========

        btnAdd.addActionListener(e -> {
            String num = JOptionPane.showInputDialog(frame, "Enter Car Number:");
            if (num == null) return; // User cancelled
            if (num.trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Car Number cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check for duplicate car number immediately
            if (isCarNumberExists(num, carQueue, parkingLot)) {
                JOptionPane.showMessageDialog(frame, "Car with number '" + num + "' already exists in the queue or parking lot.", "Duplicate Car", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String colorInput = JOptionPane.showInputDialog(frame, "Enter Car Color:");
            String finalColor = colorInput; // Assume color is valid initially

            if (colorInput == null) return; // User cancelled
            // Check if color contains only letters.
            if (!colorInput.matches("[a-zA-Z]+")) {
                JOptionPane.showMessageDialog(frame, "Invalid color. Please use letters only.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if the color is known, if not, default to white and notify user.
            if (!isKnownColor(colorInput)) {
                JOptionPane.showMessageDialog(frame, "Invalid color '" + colorInput + "'. Using default color: white.", "Color Warning", JOptionPane.WARNING_MESSAGE);
                finalColor = "white";
            }

            Car newCar = new Car(finalColor, num);
            if (carQueue.enqueue(newCar, parkingLot)) { // this persists to DB
                logArea.append("Added to queue: " + num + " (" + finalColor + ")\n");
                statusLabel.setText("Car added to queue");
                refreshSlots(slotCards, parkingLot, logArea);
            }
        });

        btnPark.addActionListener(e -> {
            boolean parked=false;
            for (ParkingBox b : parkingLot) { 
                if (b.isAvailable) { 
                    Car car = carQueue.dequeue();
                    if (car==null) { statusLabel.setText("Queue empty"); return; }
                    b.parkCar(car);
                
                    logArea.append("Parked " + car.num + " in Box " + b.id + "\n");
                    parked=true;
                    break; }
                }
            if (!parked) { 
                logArea.append("No available parking box");
                JOptionPane.showMessageDialog(frame, "Parking Slots are full");
            }
            else {
        
                statusLabel.setText("Park action complete");
                refreshSlots(slotCards, parkingLot, logArea);
            }
        });

        btnRemove.addActionListener(e -> {
            JPanel choicePanel = new JPanel();
            choicePanel.add(new JLabel("Remove car by:"));
            JRadioButton byBoxRadio = new JRadioButton("Box Number", true);
            JRadioButton byCarNumRadio = new JRadioButton("Car Number");
            ButtonGroup group = new ButtonGroup();
            group.add(byBoxRadio);
            group.add(byCarNumRadio);
            choicePanel.add(byBoxRadio);
            choicePanel.add(byCarNumRadio);

            int result = JOptionPane.showConfirmDialog(frame, choicePanel, "Select Removal Method", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                if (byBoxRadio.isSelected()) {
                    String in = JOptionPane.showInputDialog(frame, "Enter Box Number to remove:");
                    if (in == null) return;
                    try {
                        int idx = Integer.parseInt(in.trim());
                        if (idx < 1 || idx > parkingLot.size()) { JOptionPane.showMessageDialog(frame, "Invalid box number."); return; }
                        ParkingBox box = parkingLot.get(idx - 1);
                        if (box.isAvailable) { JOptionPane.showMessageDialog(frame, "Box " + idx + " is already empty."); return; }
                        box.removeCar();
                        logArea.append("Removed car from Box " + idx + "\n");
                        statusLabel.setText("Removed car from Box " + idx);
                        refreshSlots(slotCards, parkingLot, logArea);
                    } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(frame, "Invalid input. Please enter a number."); }
                } else {
                    String carNum = JOptionPane.showInputDialog(frame, "Enter Car Number to remove:");
                    if (carNum == null) return;
                    if (carNum.trim().isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Invalid input. Car Number cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    for (ParkingBox box : parkingLot) {
                        if (!box.isAvailable && box.parkedCar.num.equalsIgnoreCase(carNum.trim())) {
                            box.removeCar();
                            logArea.append("Removed car " + carNum.trim().toUpperCase() + " from Box " + box.id + "\n");
                            statusLabel.setText("Removed car " + carNum.trim().toUpperCase());
                            refreshSlots(slotCards, parkingLot, logArea);
                            return;
                        }
                    }
                    JOptionPane.showMessageDialog(frame, "Car with number '" + carNum.trim() + "' not found in the parking lot.");
                }
            }
        });

        btnViewParking.addActionListener(e -> {
            logArea.append("--- Parking Lot ---\n");
            for (ParkingBox b:parkingLot) logArea.append(b + "\n");
            logArea.append("\n");
            statusLabel.setText("Displayed parking lot");
        });

        btnViewQueue.addActionListener(e -> { logArea.append("\n--- Queue ---\n" + carQueue.display() + "\n"); statusLabel.setText("Displayed queue"); });

        btnStats.addActionListener(e -> {
            int occupied=0; for (ParkingBox b:parkingLot) if (!b.isAvailable) occupied++;
            JOptionPane.showMessageDialog(frame, "Total slots: " + parkingLot.size() + "\nOccupied: " + occupied + "\nAvailable: " + (parkingLot.size()-occupied));
        });

        btnClear.addActionListener(e -> logArea.setText(""));
        btnExit.addActionListener(e -> System.exit(0));

        frame.setVisible(true);
    }

    // Helper: create neon-style JButton
    private static JButton createNeonButton(String text, Color neon) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(250,250,252));
        b.setForeground(new Color(25,25,35));
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(new CompoundBorder(new LineBorder(neon,2), new EmptyBorder(8,12,8,12)));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBorder(new CompoundBorder(new LineBorder(neon.brighter(),3), new EmptyBorder(8,12,8,12))); }
            public void mouseExited(MouseEvent e) { b.setBorder(new CompoundBorder(new LineBorder(neon,2), new EmptyBorder(8,12,8,12))); }
        });
        return b;
    }

    // Helper: create visual card for a parking slot
    private static JPanel createSlotCard(ParkingBox box) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), new Color(255,255,255,230));
        card.setPreferredSize(new Dimension(160,120));
        card.setBorder(new EmptyBorder(8,8,8,8));

        JLabel lblId = new JLabel("Box " + box.id, SwingConstants.CENTER);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblId.setForeground(new Color(20,20,30));

        JPanel carArea = new JPanel();
        carArea.setPreferredSize(new Dimension(120,60));
        carArea.setOpaque(false);

        JLabel status = new JLabel(box.isAvailable ? "" : box.parkedCar.num, SwingConstants.CENTER);
        status.setFont(new Font("Consolas", Font.PLAIN, 12));

        card.add(lblId, BorderLayout.NORTH);
        card.add(carArea, BorderLayout.CENTER);
        card.add(status, BorderLayout.SOUTH);

        JPanel paintedCarArea = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (box.isAvailable) {
                    g2.setColor(new Color(200, 230, 200));
                    g2.fillRoundRect(10,10, getWidth()-20, getHeight()-20, 12, 12);
                    g2.setColor(new Color(120,140,120));
                    g2.drawRoundRect(10,10, getWidth()-20, getHeight()-20, 12,12);
                } else {
                    Color c = colorFromName(box.parkedCar.color);
                    g2.setColor(c);
                    g2.fillRoundRect(10,10, getWidth()-20, getHeight()-20, 12, 12);
                    g2.setColor(c.darker());
                    g2.drawRoundRect(10,10, getWidth()-20, getHeight()-20, 12,12);
                }
            }
        };
        paintedCarArea.setOpaque(false);
        card.remove(1);
        card.add(paintedCarArea, BorderLayout.CENTER);

        // click to remove car if occupied
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (!box.isAvailable) {
                    int r = JOptionPane.showConfirmDialog(card, "Remove car from Box " + box.id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (r == JOptionPane.YES_OPTION) {
                        box.removeCar();
                        Window w = SwingUtilities.getWindowAncestor(card);
                        if (w != null) { w.revalidate(); w.repaint(); }
                    }
                } else {
                    JOptionPane.showMessageDialog(card, "Box " + box.id + " is empty");
                }
            }
        });

        return card;
    }

    // refresh slot visuals after state change
    private static void refreshSlots(List<JPanel> cards, List<ParkingBox> parkingLot, JTextArea log) {
        for (int i = 0; i < cards.size(); i++) {
            JPanel old = cards.get(i);
            ParkingBox box = parkingLot.get(i);
            JPanel newCard = createSlotCard(box);
            Container parent = old.getParent();
            int idx = -1;
            for (int j = 0; j < parent.getComponentCount(); j++) if (parent.getComponent(j) == old) { idx = j; break; }
            if (idx != -1) {
                parent.remove(idx);
                parent.add(newCard, idx);
                cards.set(i, newCard);
            }
        }
        if (!cards.isEmpty()) {
            Window w = SwingUtilities.getWindowAncestor(cards.get(0));
            if (w != null) { w.revalidate(); w.repaint(); }
        }
    }

    // Helper: check if car number exists in queue or parking lot
    private static boolean isCarNumberExists(String carNum, Queue queue, List<ParkingBox> parkingLot) {
        for (ParkingBox box : parkingLot) {
            if (!box.isAvailable && box.parkedCar.num.equalsIgnoreCase(carNum.trim())) {
                return true;
            }
        }
        if (queue.containsCar(carNum.trim())) return true;
        return false;
    }

    private static boolean isKnownColor(String name) {
        if (name == null) return false;
        switch (name.trim().toLowerCase()) {
            case "red": case "blue": case "green": case "black": case "yellow":
            case "grey": case "gray": case "orange": case "purple": case "pink":
            case "brown": case "silver": case "white":
                return true;
            default: return false;
        }
    }

    private static Color colorFromName(String name) {
        name = name.trim().toLowerCase();
        switch (name) {
            case "red": return new Color(220,50,50);
            case "blue": return new Color(60,120,200);
            case "green": return new Color(34,139,34);
            case "black": return new Color(40,40,40);
            case "yellow": return new Color(230,200,40);
            case "grey": case "gray": return new Color(160,160,160);
            case "orange": return new Color(255, 140, 0);
            case "purple": return new Color(155, 89, 182);
            case "pink": return new Color(255, 105, 180);
            case "brown": return new Color(139, 69, 19);
            case "silver": return new Color(192, 192, 192);
            case "white": return new Color(240,240,240);
            default: return new Color(240,240,240);
        }
    }
}

class ParkingBox {
    int id;
    boolean isAvailable;
    Car parkedCar;

    // for DB-loading we need a constructor with id
    ParkingBox(int id) {
        this.id = id;
        this.isAvailable = true;
        this.parkedCar = null;
    }
    ParkingBox() { this(nextId()); }

    private static int nextIdCounter = 0;
    private static int nextId() { nextIdCounter++; return nextIdCounter; }

    public void parkCar(Car car) {
        this.parkedCar = car;
        this.isAvailable = false;
        DatabaseManager.updateSlotInDB(this);
        DatabaseManager.logEntry(car, this.id);
    }

    public void removeCar() {
        if (this.parkedCar != null) {
            DatabaseManager.logExit(this.parkedCar.num);
        }
        this.parkedCar = null;
        this.isAvailable = true;
        DatabaseManager.updateSlotInDB(this);
    }

    public String toString() {
        if (isAvailable) return "Box " + id + " → (EMPTY)";
        return "Box " + id + " → OCCUPIED by " + parkedCar.num + " (" + parkedCar.color + ")";
    }
}

class DatabaseManager {
    // EDIT THESE CONSTANTS to match your MySQL setup:
    private static final String DB_URL = "jdbc:mysql://localhost:3306/parking_system";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    // Initialize DB: create database/tables if missing
    static void init() {
        try {
            // Connect to MySQL server (without database) to create database if needed
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC", DB_USER, DB_PASS);
                 Statement s = conn.createStatement()) {
                s.executeUpdate("CREATE DATABASE IF NOT EXISTS parking_system");
            } catch (SQLException e) {
                // ignore: maybe DB already exists or permission issue; we'll try connecting directly
            }

            try (Connection conn = getConnection()) {
                // create tables if not exist
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS parking_slots (" +
                                    "slot_id INT PRIMARY KEY," +
                                    "is_available BOOLEAN NOT NULL," +
                                    "car_number VARCHAR(64)," +
                                    "car_color VARCHAR(64))"
                    );

                    st.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS cars_queue (" +
                                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                                    "car_number VARCHAR(64) NOT NULL," +
                                    "car_color VARCHAR(64) NOT NULL," +
                                    "position INT NOT NULL)"
                    );

                    st.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS car_history (" +
                                    "log_id INT AUTO_INCREMENT PRIMARY KEY," +
                                    "car_number VARCHAR(64)," +
                                    "car_color VARCHAR(64)," +
                                    "parked_in_slot INT," +
                                    "entry_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                                    "exit_time TIMESTAMP NULL)"
                    );
                }
            }
        } catch (SQLException ex) {
            showError("Database initialization failed: " + ex.getMessage());
        }
    }

    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // Load parking slots from DB; if none exist, return empty list (caller may populate defaults)
    static List<ParkingBox> loadParkingSlots(int defaultSlots) {
        List<ParkingBox> slots = new ArrayList<>();
        try (Connection conn = getConnection()) {
            try (Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM parking_slots")) {
                    rs.next();
                    int count = rs.getInt(1);
                    if (count == 0) {
                        // insert default rows
                        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO parking_slots (slot_id, is_available) VALUES (?, ?)")) {
                            for (int i = 1; i <= defaultSlots; i++) {
                                ps.setInt(1, i);
                                ps.setBoolean(2, true);
                                ps.addBatch();
                            }
                            ps.executeBatch();
                        }
                    }
                }
                // now read slots
                try (ResultSet rs = st.executeQuery("SELECT slot_id, is_available, car_number, car_color FROM parking_slots ORDER BY slot_id ASC")) {
                    while (rs.next()) {
                        ParkingBox box = new ParkingBox(rs.getInt("slot_id"));
                        boolean avail = rs.getBoolean("is_available");
                        box.isAvailable = avail;
                        String num = rs.getString("car_number");
                        String col = rs.getString("car_color");
                        if (!avail && num != null) {
                            box.parkedCar = new Car(col == null ? "white" : col, num);
                        }
                        slots.add(box);
                    }
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load parking slots: " + ex.getMessage());
            // fallback: create default in-memory slots
            for (int i = 1; i <= defaultSlots; i++) slots.add(new ParkingBox(i));
        }
        return slots;
    }

    // Load queue from DB (ordered by position)
    static List<Car> loadQueue() {
        List<Car> q = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT car_number, car_color FROM cars_queue ORDER BY position ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String num = rs.getString("car_number");
                String col = rs.getString("car_color");
                q.add(new Car(col, num));
            }
        } catch (SQLException ex) {
            showError("Failed to load queue: " + ex.getMessage());
        }
        return q;
    }

    // Add queue entry at the end (position is current max+1)
    static void addQueueCarToDB(Car car) {
        try (Connection conn = getConnection()) {
            // compute next position
            int pos = 1;
            try (PreparedStatement p1 = conn.prepareStatement("SELECT MAX(position) FROM cars_queue");
                 ResultSet rs = p1.executeQuery()) {
                if (rs.next()) pos = rs.getInt(1) + 1;
                if (pos <= 0) pos = 1;
            }
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO cars_queue (car_number, car_color, position) VALUES (?, ?, ?)")) {
                ps.setString(1, car.num);
                ps.setString(2, car.color);
                ps.setInt(3, pos);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            showError("Failed to add car to DB queue: " + ex.getMessage());
        }
    }

    // Remove first queue item and return it (DB-driven dequeue)
    static Car popQueueFromDB() {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("SELECT id, car_number, car_color FROM cars_queue ORDER BY position ASC LIMIT 1 FOR UPDATE")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.commit();
                        return null;
                    }
                    int id = rs.getInt("id");
                    String num = rs.getString("car_number");
                    String col = rs.getString("car_color");
                    // delete this id
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM cars_queue WHERE id = ?")) {
                        del.setInt(1, id);
                        del.executeUpdate();
                    }
                    // re-sequence positions (simple approach)
                    try (PreparedStatement reseq = conn.prepareStatement(
                            "SET @pos=0; UPDATE cars_queue SET position = (@pos := @pos + 1) ORDER BY position")) {
                        reseq.execute();
                    } catch (SQLException ignore) {
                        // some servers don't allow multi-statement; ignore resequence if fails
                    }
                    conn.commit();
                    return new Car(col, num);
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            showError("Failed to dequeue from DB: " + ex.getMessage());
            return null;
        }
    }

    // Update parking slot status in DB
    static void updateSlotInDB(ParkingBox box) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("REPLACE INTO parking_slots (slot_id, is_available, car_number, car_color) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, box.id);
            ps.setBoolean(2, box.isAvailable);
            if (box.parkedCar != null) {
                ps.setString(3, box.parkedCar.num);
                ps.setString(4, box.parkedCar.color);
            } else {
                ps.setNull(3, Types.VARCHAR);
                ps.setNull(4, Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            showError("Failed to update slot in DB: " + ex.getMessage());
        }
    }

    // Log entry event
    static void logEntry(Car car, int slotId) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO car_history (car_number, car_color, parked_in_slot) VALUES (?, ?, ?)")) {
            ps.setString(1, car.num);
            ps.setString(2, car.color);
            ps.setInt(3, slotId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            showError("Failed to log entry: " + ex.getMessage());
        }
    }

    // Log exit (set exit_time)
    static void logExit(String carNumber) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE car_history SET exit_time = CURRENT_TIMESTAMP WHERE car_number = ? AND exit_time IS NULL ORDER BY entry_time DESC LIMIT 1")) {
            ps.setString(1, carNumber);
            ps.executeUpdate();
        } catch (SQLException ex) {
            showError("Failed to log exit: " + ex.getMessage());
        }
    }

    // Clear queue in DB (utility)
    static void clearQueueInDB() {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM cars_queue");
        } catch (SQLException ex) {
            showError("Failed to clear DB queue: " + ex.getMessage());
        }
    }

    static void showError(String msg) {
        // print to console and show dialog if GUI present
        System.err.println(msg);
        try { SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, msg, "Database Error", JOptionPane.ERROR_MESSAGE)); } catch (Exception ignored) {}
    }
}
