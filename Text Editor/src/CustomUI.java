import javax.swing.*;
import java.awt.*;

public class CustomUI {

    // MenuBar এবং ToolBar-এর জন্য Custom Dark Theme Apply করে
    public static void applyCustomTheme(JMenuBar menuBar, JToolBar toolBar) {
        Color darkBg = new Color(50, 52, 54);
        menuBar.setBackground(darkBg);
        menuBar.setOpaque(true);

        for (Component c : menuBar.getComponents()) {
            if (c instanceof JMenu) {
                c.setForeground(Color.WHITE);
            }
        }

        toolBar.setBackground(darkBg);
        toolBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        toolBar.setFloatable(false);
        toolBar.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
    }

    // ToolBar Button তৈরির Helper Method (Top Icon & Bottom Text)
    public static JButton createToolbarButton(String text, String symbol, Color iconColor) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(new Color(60, 63, 65));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(65, 48));
        button.setBorder(BorderFactory.createLineBorder(new Color(80, 83, 85), 1));

        JLabel symbolLabel = new JLabel(symbol, SwingConstants.CENTER);
        symbolLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 16));
        symbolLabel.setForeground(iconColor);

        JLabel textLabel = new JLabel(text, SwingConstants.CENTER);
        textLabel.setFont(new Font("Arial", Font.PLAIN, 9));
        textLabel.setForeground(Color.WHITE);

        button.add(symbolLabel, BorderLayout.CENTER);
        button.add(textLabel, BorderLayout.SOUTH);

        return button;
    }
}