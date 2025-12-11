import javax.swing.*;
import java.awt.*;

public class SlipPrinterWindow extends JFrame {

    private JTextArea slipArea;

    public SlipPrinterWindow(String receiptText) {
        setTitle("Printing Slip...");
        setSize(420, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JLabel title = new JLabel("Printing Slip...", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(50, 80, 200));
        add(title, BorderLayout.NORTH);

        slipArea = new JTextArea();
        slipArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        slipArea.setEditable(false);
        slipArea.setBackground(Color.WHITE);
        slipArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        add(new JScrollPane(slipArea), BorderLayout.CENTER);

        typeWriterEffect(receiptText, 25);

        setVisible(true);
    }

    private void typeWriterEffect(String text, int delay) {
        Timer timer = new Timer(delay, null);
        final int[] index = {0};

        timer.addActionListener(e -> {
            if (index[0] < text.length()) {
                slipArea.append(String.valueOf(text.charAt(index[0])));
                index[0]++;
            } else {
                timer.stop();
            }
        });

        timer.start();
    }
}