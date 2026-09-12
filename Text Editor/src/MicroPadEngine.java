import javax.swing.*;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MicroPadEngine extends JFrame {
    
    // 1. GLOBAL VARIABLES & COMPONENTS
    private JTextArea textArea = new JTextArea();
    private File currentFile = null;
    private int fontSize = 14;

    // UI Components: Find & Replace Bar
    private JPanel findReplacePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private JTextField findField = new JTextField(12);
    private JTextField replaceField = new JTextField(12);
    private JButton btnFindNext = new JButton("Find");
    private JButton btnReplace = new JButton("Replace");
    private JButton btnReplaceAll = new JButton("Replace All");
    private JButton btnCloseFind = new JButton("✕");

    // 2. CONSTRUCTOR (UI INITIALIZATION)
    public MicroPadEngine() {
        // Main Frame Configuration
        setTitle("MicroPad Text Editor");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Undo/Redo Manager Instance
        UndoManager undoManager = new UndoManager();

        // A. MENU BAR SETUP
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu editMenu = new JMenu("Edit");
        JMenu viewMenu = new JMenu("View");
        JMenu helpMenu = new JMenu("Help");

        // File Menu Options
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

        // Edit Menu Options
        JMenuItem undoItem = new JMenuItem("Undo");
        JMenuItem redoItem = new JMenuItem("Redo");
        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");
        JMenuItem deleteLineItem = new JMenuItem("Delete Line");
        JMenuItem findReplaceItem = new JMenuItem("Find & Replace");

        editMenu.add(undoItem);
        editMenu.add(redoItem);
        editMenu.addSeparator();
        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        editMenu.addSeparator();
        editMenu.add(deleteLineItem);
        editMenu.addSeparator();
        editMenu.add(findReplaceItem);

        // View Menu Options
        JMenuItem zoomInItem = new JMenuItem("Zoom In");
        JMenuItem zoomOutItem = new JMenuItem("Zoom Out");

        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);

        // Help Menu Option
        JMenuItem helpItem = new JMenuItem("Documentation & About");
        helpMenu.add(helpItem);

        // Assemble Menu Bar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);

        // B. TOOLBAR SETUP
        JToolBar toolBar = new JToolBar();
        JButton btnInsert = CustomUI.createToolbarButton("Insert Mode", "+", new Color(46, 204, 113));
        JButton btnDelete = CustomUI.createToolbarButton("Delete Line", "🗑", new Color(231, 76, 60));
        JButton btnQuitEditor = CustomUI.createToolbarButton("Quit Editor", "➔", new Color(236, 240, 241));

        toolBar.add(btnInsert);
        toolBar.add(btnDelete);
        toolBar.add(btnQuitEditor);

        // Apply Custom Theme
        CustomUI.applyCustomTheme(menuBar, toolBar);

        // Top Header Construction
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 52, 54));
        headerPanel.add(menuBar, BorderLayout.WEST);
        headerPanel.add(toolBar, BorderLayout.EAST);

        // C. FIND & REPLACE PANEL SETUP
        findReplacePanel.setBackground(new Color(60, 63, 65));
        
        JLabel findLabel = new JLabel("Find:");
        findLabel.setForeground(Color.WHITE);
        JLabel replaceLabel = new JLabel("Replace:");
        replaceLabel.setForeground(Color.WHITE);

        findReplacePanel.add(findLabel);
        findReplacePanel.add(findField);
        findReplacePanel.add(btnFindNext);
        findReplacePanel.add(replaceLabel);
        findReplacePanel.add(replaceField);
        findReplacePanel.add(btnReplace);
        findReplacePanel.add(btnReplaceAll);
        findReplacePanel.add(btnCloseFind);

        // Hide panel by default (Collapsible feature)
        findReplacePanel.setVisible(false);

        // Combine Top Header with Find & Replace Panel
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(headerPanel, BorderLayout.NORTH);
        topContainer.add(findReplacePanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        // D. MAIN EDITOR SURFACE
        textArea.setFont(new Font("Consolas", Font.PLAIN, fontSize));
        textArea.setBackground(new Color(235, 243, 250));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Track Text Edits for Undo/Redo
        textArea.getDocument().addUndoableEditListener(e -> undoManager.addEdit(e.getEdit()));

        // 3. EVENT LISTENERS & ACTION HANDLING
        
        // File Actions
        newItem.addActionListener(e -> { textArea.setText(""); currentFile = null; });
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile(false));
        saveAsItem.addActionListener(e -> saveFile(true));
        exitItem.addActionListener(e -> System.exit(0));
        btnQuitEditor.addActionListener(e -> System.exit(0));

        // Edit Actions
        cutItem.addActionListener(e -> textArea.cut());
        copyItem.addActionListener(e -> textArea.copy());
        pasteItem.addActionListener(e -> textArea.paste());
        undoItem.addActionListener(e -> { if (undoManager.canUndo()) undoManager.undo(); });
        redoItem.addActionListener(e -> { if (undoManager.canRedo()) undoManager.redo(); });

        deleteLineItem.addActionListener(e -> deleteCurrentLine());
        btnDelete.addActionListener(e -> deleteCurrentLine());

        // View Actions (Font Scaling)
        zoomInItem.addActionListener(e -> updateFontSize(2));
        zoomOutItem.addActionListener(e -> updateFontSize(-2));

        // Help Dialog Action
        helpItem.addActionListener(e -> new HelpDialog(this).setVisible(true));

        // Find & Replace Panel Actions
        findReplaceItem.addActionListener(e -> {
            boolean isVisible = findReplacePanel.isVisible();
            findReplacePanel.setVisible(!isVisible);
            topContainer.revalidate();
        });

        btnCloseFind.addActionListener(e -> {
            findReplacePanel.setVisible(false);
            textArea.getHighlighter().removeAllHighlights();
            topContainer.revalidate();
        });

        btnFindNext.addActionListener(e -> highlightText(findField.getText()));
        btnReplace.addActionListener(e -> replaceOne(findField.getText(), replaceField.getText()));
        btnReplaceAll.addActionListener(e -> replaceAll(findField.getText(), replaceField.getText()));

        setVisible(true);
    }

    // 4. HELPER METHODS & CORE LOGIC

    // Highlight search terms using Java Regex
    private void highlightText(String query) {
        Highlighter highlighter = textArea.getHighlighter();
        highlighter.removeAllHighlights();

        if (query.isEmpty()) return;

        try {
            String text = textArea.getText();
            Pattern pattern = Pattern.compile(Pattern.quote(query), Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(text);
            Highlighter.HighlightPainter painter = new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW);

            while (matcher.find()) {
                highlighter.addHighlight(matcher.start(), matcher.end(), painter);
            }
        } catch (Exception ex) {}
    }

    // Replace first occurrence of target text
    private void replaceOne(String target, String replacement) {
        if (target.isEmpty()) return;
        
        String text = textArea.getText();
        Pattern pattern = Pattern.compile(Pattern.quote(target), Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            textArea.replaceRange(replacement, matcher.start(), matcher.end());
            highlightText(target);
        }
    }

    // Replace all occurrences of target text
    private void replaceAll(String target, String replacement) {
        if (target.isEmpty()) return;

        String text = textArea.getText();
        String updatedText = text.replaceAll("(?i)" + Pattern.quote(target), replacement);
        textArea.setText(updatedText);
        highlightText(replacement);
    }

    // Adjust Editor Font Size
    private void updateFontSize(int change) {
        fontSize += change;
        if (fontSize < 8) fontSize = 8;
        textArea.setFont(new Font("Consolas", Font.PLAIN, fontSize));
    }

    // Remove the line where cursor is currently positioned
    private void deleteCurrentLine() {
        try {
            int offset = textArea.getCaretPosition();
            int line = textArea.getLineOfOffset(offset);
            int start = textArea.getLineStartOffset(line);
            int end = textArea.getLineEndOffset(line);
            textArea.getDocument().remove(start, end - start);
        } catch (Exception ex) {}
    }

    // Save File Operation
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

    // Open File Operation
    private void openFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fc.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(currentFile))) {
                textArea.read(reader, null);
            } catch (Exception ex) {}
        }
    }

    // 5. MAIN METHOD (APPLICATION ENTRY POINT)
    public static void main(String[] args) {
        new MicroPadEngine();
    }
}