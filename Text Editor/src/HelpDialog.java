import javax.swing.*;

public class HelpDialog extends JDialog {

    public HelpDialog(JFrame parent) {
        super(parent, "Help & Documentation", true);
        setSize(450, 320);
        setLocationRelativeTo(parent);

        // Original HTML content preserved
        String htmlContent = "<html><body style='font-family: Arial; padding: 12px; color: #333;'>"
                + "<h2 style='color: #2c3e50; border-bottom: 2px solid #3498db;'>MicroPad Editor Help</h2>"
                + "<p><b>Developer Documentation & Features:</b></p>"
                + "<ul>"
                + "<li><b>File Operations:</b> Open, Save, and create New text files easily.</li>"
                + "<li><b>Delete Line:</b> Quick removal of active lines via Edit menu or Toolbar.</li>"
                + "<li><b>Shortcuts:</b> Basic Cut, Copy, and Paste options supported.</li>"
                + "</ul>"
                + "<hr><p style='font-size: 11px; color: #666;'>Developer: <b>Razibull Hasan</b><br>"
                + "Project: MicroPad Text Editor v1.0</p>"
                + "</body></html>";

        JEditorPane pane = new JEditorPane("text/html", htmlContent);
        pane.setEditable(false);
        add(new JScrollPane(pane));
    }
}
