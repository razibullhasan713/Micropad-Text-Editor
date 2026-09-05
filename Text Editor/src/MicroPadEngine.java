import javax.swing.*;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.io.*;

public class MicroPadEngine extends JFrame {

    private JTextArea textArea = new JTextArea();
    private File currentFile = null;
    private int fontSize = 14;

    public MicroPadEngine() {
        setTitle("MicroPad Text Editor");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        UndoManager undoManager = new UndoManager();

        // 1. Menu Bar Setup
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu editMenu = new JMenu("Edit");
        JMenu viewMenu = new JMenu("View");
        JMenu helpMenu = new JMenu("Help");

        // File Items
        JMenuItem newItem = new JMenuItem("New File");
        JMenuItem openItem = new JMenuItem("Open File");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As");
        JMenuItem exitItem = new JMenuItem("Quit");

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Edit Items
        JMenuItem undoItem = new JMenuItem("Undo");
        JMenuItem redoItem = new JMenuItem("Redo");
        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");
        JMenuItem deleteLineItem = new JMenuItem("Delete Line");

        editMenu.add(undoItem);
        editMenu.add(redoItem);
        editMenu.addSeparator();
        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        editMenu.addSeparator();
        editMenu.add(deleteLineItem);

        // View Items
        JMenuItem zoomInItem = new JMenuItem("Zoom In");
        JMenuItem zoomOutItem = new JMenuItem("Zoom Out");

        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);

        // Help Item
        JMenuItem helpItem = new JMenuItem("Documentation & About");
        helpMenu.add(helpItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);

        // 2. Toolbar Setup
        JToolBar toolBar = new JToolBar();
        JButton btnInsert = CustomUI.createToolbarButton("Insert Mode", "+", new Color(46, 204, 113));
        JButton btnDelete = CustomUI.createToolbarButton("Delete Line", "🗑", new Color(231, 76, 60));
        JButton btnQuitEditor = CustomUI.createToolbarButton("Quit Editor", "➔", new Color(236, 240, 241));

        toolBar.add(btnInsert);
        toolBar.add(btnDelete);
        toolBar.add(btnQuitEditor);

        // Apply Custom Theme
        CustomUI.applyCustomTheme(menuBar, toolBar);

        // Combine Top Header Container
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 52, 54));
        headerPanel.add(menuBar, BorderLayout.WEST);
        headerPanel.add(toolBar, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 3. Main Editor Surface
        textArea.setFont(new Font("Consolas", Font.PLAIN, fontSize));
        textArea.setBackground(new Color(235, 243, 250));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Attach Undo Listener
        textArea.getDocument().addUndoableEditListener(e -> undoManager.addEdit(e.getEdit()));

        // --- Core Event Listeners ---
        newItem.addActionListener(e -> { textArea.setText(""); currentFile = null; });
        exitItem.addActionListener(e -> System.exit(0));
        btnQuitEditor.addActionListener(e -> System.exit(0));

        // Cut, Copy, Paste, Undo, Redo
        cutItem.addActionListener(e -> textArea.cut());
        copyItem.addActionListener(e -> textArea.copy());
        pasteItem.addActionListener(e -> textArea.paste());
        undoItem.addActionListener(e -> { if (undoManager.canUndo()) undoManager.undo(); });
        redoItem.addActionListener(e -> { if (undoManager.canRedo()) undoManager.redo(); });

        // Delete Line Action
        deleteLineItem.addActionListener(e -> deleteCurrentLine());
        btnDelete.addActionListener(e -> deleteCurrentLine());

        // Zoom Actions
        zoomInItem.addActionListener(e -> updateFontSize(2));
        zoomOutItem.addActionListener(e -> updateFontSize(-2));

        // File Save/Open Actions
        saveItem.addActionListener(e -> saveFile(false));
        saveAsItem.addActionListener(e -> saveFile(true));
        openItem.addActionListener(e -> openFile());

        // Open Help Dialog
        helpItem.addActionListener(e -> new HelpDialog(this).setVisible(true));

        setVisible(true);
    }

    // Helper method for zoom adjustments
    private void updateFontSize(int change) {
        fontSize += change;
        if (fontSize < 8) fontSize = 8;
        textArea.setFont(new Font("Consolas", Font.PLAIN, fontSize));
    }

    // Helper method to delete selected line
    private void deleteCurrentLine() {
        try {
            int offset = textArea.getCaretPosition();
            int line = textArea.getLineOfOffset(offset);
            int start = textArea.getLineStartOffset(line);
            int end = textArea.getLineEndOffset(line);
            textArea.getDocument().remove(start, end - start);
        } catch (Exception ex) {}
    }

    // Helper method to handle saving logic
    private void saveFile(boolean saveAs) {
        if (saveAs || currentFile == null) {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                currentFile = fc.getSelectedFile();
            } else return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile))) {
            textArea.write(writer);
        } catch (Exception ex) {}
    }

    // Helper method to open text files
    private void openFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fc.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(currentFile))) {
                textArea.read(reader, null);
            } catch (Exception ex) {}
        }
    }

    public static void main(String[] args) {
        new MicroPadEngine();
    }
}