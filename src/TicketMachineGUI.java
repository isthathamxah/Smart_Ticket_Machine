import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class TicketMachineGUI extends JFrame {

    private JComboBox<String> transportCombo;
    private JComboBox<String> originCombo;
    private JComboBox<String> destCombo;
    private JComboBox<String> classCombo;
    private JSpinner qtySpinner;
    private JCheckBox insuranceCB;
    private JCheckBox mealCB;
    private JLabel fareLabel;
    private JTextArea receiptArea;

    private final Map<String, Integer> baseFare = new HashMap<>();

    public TicketMachineGUI() {
        setTitle("BLDM Ticket Machine");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(14, 14));

        loadFareTable();

        add(buildHeader(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(560);
        split.setResizeWeight(0.6);
        split.setLeftComponent(buildControlPanel());
        split.setRightComponent(buildReceiptPanel());
        split.setBorder(null);

        add(split, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);

        calculateFareAndUpdateLabel();
    }

    private void loadFareTable() {
        String[] cities = {"Karachi", "Lahore", "Islamabad", "Quetta", "Peshawar"};
        setFare("Karachi", "Lahore", 4200);
        setFare("Karachi", "Islamabad", 5000);
        setFare("Karachi", "Quetta", 5200);
        setFare("Karachi", "Peshawar", 6000);
        setFare("Lahore", "Islamabad", 1800);
        setFare("Lahore", "Quetta", 6200);
        setFare("Lahore", "Peshawar", 3000);
        setFare("Islamabad", "Quetta", 7000);
        setFare("Islamabad", "Peshawar", 1600);
        setFare("Quetta", "Peshawar", 6800);

        for (String c : cities) setFare(c, c, 250);
    }

    private void setFare(String a, String b, int fare) {
        baseFare.put(key(a, b), fare);
        baseFare.put(key(b, a), fare);
    }

    private String key(String a, String b) {
        return a + "->" + b;
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 12, 0, 12));

        JLabel title = new JLabel("BLDM Ticket Machine");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(42, 85, 230));

        JLabel subtitle = new JLabel("Buy bus & train tickets quickly ✨");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.DARK_GRAY);

        p.add(title, BorderLayout.WEST);
        p.add(subtitle, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildControlPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        card.setBackground(Color.WHITE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 12, 10, 12);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        // Transport
        c.gridx = 0; c.gridy = 0;
        card.add(makeLabel("Transport:"), c);
        c.gridx = 1;
        transportCombo = new JComboBox<>(new String[]{"Train", "Bus"});
        styleControl(transportCombo);
        card.add(transportCombo, c);

        // Origin
        c.gridx = 0; c.gridy = 1;
        card.add(makeLabel("Origin:"), c);
        c.gridx = 1;
        originCombo = new JComboBox<>(new String[]{"Karachi", "Lahore", "Islamabad", "Quetta", "Peshawar"});
        styleControl(originCombo);
        card.add(originCombo, c);

        // Destination
        c.gridx = 0; c.gridy = 2;
        card.add(makeLabel("Destination:"), c);
        c.gridx = 1;
        destCombo = new JComboBox<>(new String[]{"Karachi", "Lahore", "Islamabad", "Quetta", "Peshawar"});
        styleControl(destCombo);
        card.add(destCombo, c);

        // Class
        c.gridx = 0; c.gridy = 3;
        card.add(makeLabel("Class:"), c);
        c.gridx = 1;
        classCombo = new JComboBox<>(new String[]{"Economy", "Business", "First"});
        styleControl(classCombo);
        card.add(classCombo, c);

        // Quantity
        c.gridx = 0; c.gridy = 4;
        card.add(makeLabel("Quantity:"), c);
        c.gridx = 1;
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        styleControl(qtySpinner);
        card.add(qtySpinner, c);

        // Add-ons
        c.gridx = 0; c.gridy = 5;
        card.add(makeLabel("Add-ons:"), c);
        c.gridx = 1;
        JPanel addons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addons.setOpaque(false);

        insuranceCB = new JCheckBox("Travel Insurance (+200)");
        mealCB = new JCheckBox("Meal (+350)");

        insuranceCB.setOpaque(false);
        mealCB.setOpaque(false);

        addons.add(insuranceCB);
        addons.add(mealCB);
        card.add(addons, c);

        // Fare display
        c.gridx = 0; c.gridy = 6;
        card.add(makeLabel("Estimated Fare:"), c);
        c.gridx = 1;
        fareLabel = new JLabel("PKR 0");
        fareLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        fareLabel.setForeground(new Color(10, 130, 90));
        card.add(fareLabel, c);

        // Fare listeners
        ActionListener recalcAL = e -> calculateFareAndUpdateLabel();
        transportCombo.addActionListener(recalcAL);
        originCombo.addActionListener(recalcAL);
        destCombo.addActionListener(recalcAL);
        classCombo.addActionListener(recalcAL);
        qtySpinner.addChangeListener(e -> calculateFareAndUpdateLabel());
        insuranceCB.addActionListener(recalcAL);
        mealCB.addActionListener(recalcAL);

        main.add(card, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton buyBtn = new JButton("Purchase");
        stylePrimaryButton(buyBtn);
        JButton resetBtn = new JButton("Reset");
        styleSecondaryButton(resetBtn);
        btnRow.add(buyBtn);
        btnRow.add(resetBtn);

        buyBtn.addActionListener(e -> onPurchase());
        resetBtn.addActionListener(e -> onReset());

        main.add(btnRow, BorderLayout.SOUTH);

        return main;
    }

    private JPanel buildReceiptPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel lbl = new JLabel("Receipt & Preview");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p.add(lbl, BorderLayout.NORTH);

        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        receiptArea.setBorder(new LineBorder(new Color(230,230,230), 1, true));
        receiptArea.setText("Your ticket details will appear here.");

        p.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(new EmptyBorder(6, 12, 12, 12));

        JLabel help = new JLabel("Tip: Press TAB to move between fields.");
        help.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        help.setForeground(Color.GRAY);

        footer.add(help, BorderLayout.WEST);
        return footer;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return l;
    }

    private void styleControl(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comp.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        comp.setPreferredSize(new Dimension(260, 34));
    }

    private void stylePrimaryButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(new Color(42, 85, 230)); // BLDM Royal Blue
        b.setForeground(Color.BLUE);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(140, 38));
        b.setBorder(new LineBorder(new Color(25, 55, 180), 2, true)); // darker outline
    }

    private void styleSecondaryButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setBackground(new Color(255, 102, 102)); // Soft warning red (visible but elegant)
        b.setForeground(Color.RED);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110, 36));
        b.setBorder(new LineBorder(new Color(200, 60, 60), 2, true)); // clean red outline
    }

    private void calculateFareAndUpdateLabel() {
        String origin = (String) originCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();
        String cls = (String) classCombo.getSelectedItem();
        int qty = (Integer) qtySpinner.getValue();

        int base = baseFare.getOrDefault(key(origin, dest), 1000);

        double mult = 1.0;
        if (cls.equals("Business")) mult = 1.5;
        if (cls.equals("First")) mult = 2.2;

        int addon = 0;
        if (insuranceCB.isSelected()) addon += 200;
        if (mealCB.isSelected()) addon += 350;

        double total = (base * mult + addon) * qty;
        fareLabel.setText(String.format("PKR %, .0f", total).replace(" ", ""));
    }

    private void onPurchase() {
        String transport = (String) transportCombo.getSelectedItem();
        String origin = (String) originCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();
        String cls = (String) classCombo.getSelectedItem();
        int qty = (Integer) qtySpinner.getValue();
        boolean ins = insuranceCB.isSelected();
        boolean meal = mealCB.isSelected();
        String fareText = fareLabel.getText();

        StringBuilder sb = new StringBuilder();
        sb.append("===== BLDM Ticket Receipt =====\n");
        sb.append("Date: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("Transport: ").append(transport).append("\n");
        sb.append("From: ").append(origin).append("   To: ").append(dest).append("\n");
        sb.append("Class: ").append(cls).append("   Quantity: ").append(qty).append("\n");
        sb.append("Add-ons: ").append(ins ? "Insurance " : "").append(meal ? ", Meal" : "").append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Total: ").append(fareText).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Thank you for booking with BLDM!\n");

        receiptArea.setText(sb.toString());

        new SlipPrinterWindow(sb.toString()); // NEW PRINT WINDOW

        try {
            String fileName = "ticket_receipt_" + System.currentTimeMillis() + ".txt";
            FileWriter fw = new FileWriter(fileName);
            fw.write(sb.toString());
            fw.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save receipt!");
        }
    }

    private void onReset() {
        transportCombo.setSelectedIndex(0);
        originCombo.setSelectedIndex(0);
        destCombo.setSelectedIndex(0);
        classCombo.setSelectedIndex(0);
        qtySpinner.setValue(1);
        insuranceCB.setSelected(false);
        mealCB.setSelected(false);
        fareLabel.setText("PKR 0");
        receiptArea.setText("Your ticket details will appear here.");
        calculateFareAndUpdateLabel();
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new TicketMachineGUI().setVisible(true));
    }
}
