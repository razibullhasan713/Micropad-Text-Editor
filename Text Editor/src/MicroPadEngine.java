import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MicroPadEngine extends JFrame {

    // GLOBAL COMPONENTS & TABBED WORKSPACE
   
    private JTabbedPane tabbedPane = new JTabbedPane();
    private int fontSize = 14;

    //  UI Components: Find & Replace Bar
   
    private JPanel findReplacePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private JTextField findField = new JTextField(10);
    private JTextField replaceField = new JTextField(10);
    private JButton btnFindNext = new JButton("Find");
    private JButton btnReplace = new JButton("Replace");
    private JButton btnReplaceAll = new JButton("Replace All");
    private JButton btnCloseFind = new JButton("✕");

    //  UI Components: Bottom Status Bar
    
    private JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 3));
    private JLabel lblCaretPos = new JLabel("Line: 1 | Col: 1");
    private JLabel lblWordCount = new JLabel("Words: 0");
    private JLabel lblGitStatus = new JLabel("Git: Not Repository");

    
    // WEEK 8 DATA MODEL: TAB STATE ISOLATION
    
    private class EditorTab {
        JTextArea textArea = new JTextArea();
        File currentFile = null;
        UndoManager undoManager = new UndoManager();
        boolean isModified = false;

        public EditorTab() {
            textArea.setFont(new Font("Consolas", Font.PLAIN, fontSize));
            textArea.setBackground(new Color(235, 243, 250));
            textArea.getDocument().addUndoableEditListener(e -> undoManager.addEdit(e.getEdit()));

            // Unsaved change listener
            textArea.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { markAsModified(); }
                public void removeUpdate(DocumentEvent e) { markAsModified(); }
                public void changedUpdate(DocumentEvent e) { markAsModified(); }
            });

            // Caret listener for Status Bar metrics
            textArea.addCaretListener(e -> updateStatusBar());
        }

        private void markAsModified() {
            if (!isModified) {
                isModified = true;
                int idx = tabbedPane.indexOfComponent(getScrollPane());
                if (idx != -1) {
                    String title = tabbedPane.getTitleAt(idx);
                    if (!title.endsWith("*")) {
                        tabbedPane.setTitleAt(idx, title + "*");
                    }
                }
            }
            updateStatusBar();
        }

        public JScrollPane getScrollPane() {
            return (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, textArea);
        }
    }


    // 2. CONSTRUCTOR (UI INITIALIZATION)
   
    public MicroPadEngine() {
        setTitle("MicroPad Text Editor");
        setSize(900, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

       
        // A. MENU BAR SETUP
       
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu editMenu = new JMenu("Edit");
        JMenu viewMenu = new JMenu("View");
        JMenu helpMenu = new JMenu("Help");

        // File Menu Items
        JMenuItem newItem = new JMenuItem("New File");
        JMenuItem openItem = new JMenuItem("Open File");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As");
        JMenuItem closeTabItem = new JMenuItem("Close Tab");
        JMenuItem exitItem = new JMenuItem("Quit");

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.add(closeTabItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Edit Menu Items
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

        // View Menu Items
        JMenuItem zoomInItem = new JMenuItem("Zoom In");
        JMenuItem zoomOutItem = new JMenuItem("Zoom Out");

        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);

        // Help Menu Item
        JMenuItem helpItem = new JMenuItem("Documentation & About");
        helpMenu.add(helpItem);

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

        CustomUI.applyCustomTheme(menuBar, toolBar);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 52, 54));
        headerPanel.add(menuBar, BorderLayout.WEST);
        headerPanel.add(toolBar, BorderLayout.EAST);

       
        // C. FIND & REPLACE PANEL 
       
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

        findReplacePanel.setVisible(false);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(headerPanel, BorderLayout.NORTH);
        topContainer.add(findReplacePanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        
        // D. TABBED WORKSPACE SETUP (WEEK 8)
        
        add(tabbedPane, BorderLayout.CENTER);
        addNewTab("Untitled 1", new EditorTab());

        tabbedPane.addChangeListener(e -> updateStatusBar());

        
        // E. STATUS BAR SETUP 
        
        statusBar.setBackground(new Color(40, 42, 44));
        lblCaretPos.setForeground(Color.LIGHT_GRAY);
        lblWordCount.setForeground(Color.LIGHT_GRAY);
        lblGitStatus.setForeground(Color.CYAN);

        statusBar.add(lblGitStatus);
        statusBar.add(new JLabel(" | ")).setForeground(Color.GRAY);
        statusBar.add(lblWordCount);
        statusBar.add(new JLabel(" | ")).setForeground(Color.GRAY);
        statusBar.add(lblCaretPos);

        add(statusBar, BorderLayout.SOUTH);

       
        // 3. EVENT LISTENERS
        
        newItem.addActionListener(e -> addNewTab("Untitled " + (tabbedPane.getTabCount() + 1), new EditorTab()));
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile(false));
        saveAsItem.addActionListener(e -> saveFile(true));
        closeTabItem.addActionListener(e -> closeTab(tabbedPane.getSelectedIndex()));
        exitItem.addActionListener(e -> System.exit(0));
        btnQuitEditor.addActionListener(e -> System.exit(0));

        // Edit Operations for Active Tab
        cutItem.addActionListener(e -> { EditorTab t = getActiveTab(); if (t != null) t.textArea.cut(); });
        copyItem.addActionListener(e -> { EditorTab t = getActiveTab(); if (t != null) t.textArea.copy(); });
        pasteItem.addActionListener(e -> { EditorTab t = getActiveTab(); if (t != null) t.textArea.paste(); });
        undoItem.addActionListener(e -> { EditorTab t = getActiveTab(); if (t != null && t.undoManager.canUndo()) t.undoManager.undo(); });
        redoItem.addActionListener(e -> { EditorTab t = getActiveTab(); if (t != null && t.undoManager.canRedo()) t.undoManager.redo(); });

        deleteLineItem.addActionListener(e -> deleteCurrentLine());
        btnDelete.addActionListener(e -> deleteCurrentLine());

        zoomInItem.addActionListener(e -> updateFontSize(2));
        zoomOutItem.addActionListener(e -> updateFontSize(-2));

        helpItem.addActionListener(e -> new HelpDialog(this).setVisible(true));

        // Find & Replace Actions
        findReplaceItem.addActionListener(e -> {
            findReplacePanel.setVisible(!findReplacePanel.isVisible());
            topContainer.revalidate();
        });

        btnCloseFind.addActionListener(e -> {
            findReplacePanel.setVisible(false);
            EditorTab t = getActiveTab();
            if (t != null) t.textArea.getHighlighter().removeAllHighlights();
            topContainer.revalidate();
        });

        btnFindNext.addActionListener(e -> highlightText(findField.getText()));
        btnReplace.addActionListener(e -> replaceOne(findField.getText(), replaceField.getText()));
        btnReplaceAll.addActionListener(e -> replaceAll(findField.getText(), replaceField.getText()));

        setVisible(true);
    }

    
    // 4. HELPER METHODS & TAB MANAGEMENT 
   

    private EditorTab getActiveTab() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx == -1) return null;
        JScrollPane sp = (JScrollPane) tabbedPane.getComponentAt(idx);
        JViewport vp = sp.getViewport();
        JTextArea ta = (JTextArea) vp.getView();

        for (Component c : tabbedPane.getComponents()) {
            if (c instanceof JScrollPane) {
                JScrollPane s = (JScrollPane) c;
                if (s.getViewport().getView() == ta) {
                    return (EditorTab) ta.getClientProperty("tabObject");
                }
            }
        }
        return null;
    }

    private void addNewTab(String title, EditorTab tab) {
        JScrollPane scrollPane = new JScrollPane(tab.textArea);
        tab.textArea.putClientProperty("tabObject", tab);
        tabbedPane.addTab(title, scrollPane);

        int idx = tabbedPane.indexOfComponent(scrollPane);
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlHeader.setOpaque(false);
        JLabel lblTitle = new JLabel(title + "  ");
        JButton btnClose = new JButton("✕");
        btnClose.setBorder(null);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusable(false);
        btnClose.setForeground(Color.RED);

        btnClose.addActionListener(e -> {
            int closeIdx = tabbedPane.indexOfComponent(scrollPane);
            closeTab(closeIdx);
        });

        pnlHeader.add(lblTitle);
        pnlHeader.add(btnClose);
        tabbedPane.setTabComponentAt(idx, pnlHeader);
        tabbedPane.setSelectedIndex(idx);
    }

    private void closeTab(int index) {
        if (index == -1) return;
        EditorTab tab = getActiveTab();

        if (tab != null && tab.isModified) {
            int result = JOptionPane.showConfirmDialog(this,
                    "Do you want to save changes before closing?",
                    "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION);

            if (result == JOptionPane.YES_OPTION) {
                saveFile(false);
            } else if (result == JOptionPane.CANCEL_OPTION) {
                return;
            }
        }

        tabbedPane.removeTabAt(index);
        if (tabbedPane.getTabCount() == 0) {
            addNewTab("Untitled 1", new EditorTab());
        }
    }

    
    // 5. LIVE GIT TRACKER & STATUS BAR 
   

    private void updateStatusBar() {
        EditorTab tab = getActiveTab();
        if (tab == null) return;

        try {
            int caretPos = tab.textArea.getCaretPosition();
            int line = tab.textArea.getLineOfOffset(caretPos) + 1;
            int col = caretPos - tab.textArea.getLineStartOffset(line - 1) + 1;
            lblCaretPos.setText("Line: " + line + " | Col: " + col);
        } catch (Exception ex) {
            lblCaretPos.setText("Line: 1 | Col: 1");
        }

        String text = tab.textArea.getText().trim();
        int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        lblWordCount.setText("Words: " + words);

        if (tab.currentFile != null) {
            lblGitStatus.setText("Git: " + fetchGitStatus(tab.currentFile));
        } else {
            lblGitStatus.setText("Git: Untracked (New)");
        }
    }

    private String fetchGitStatus(File file) {
        try {
            File parentDir = file.getParentFile();
            ProcessBuilder pb = new ProcessBuilder("git", "status", "--porcelain", file.getName());
            pb.directory(parentDir);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String output = reader.readLine();

            if (output == null || output.trim().isEmpty()) {
                return "Unmodified";
            } else if (output.startsWith("??")) {
                return "Untracked";
            } else if (output.contains("M")) {
                return "Modified";
            }
        } catch (Exception e) {
            return "No Git Workspace";
        }
        return "Unknown";
    }

    
    // 6. CORE EDITOR UTILITIES


    private void highlightText(String query) {
        EditorTab tab = getActiveTab();
        if (tab == null) return;

        Highlighter highlighter = tab.textArea.getHighlighter();
        highlighter.removeAllHighlights();

        if (query.isEmpty()) return;

        try {
            String text = tab.textArea.getText();
            Pattern pattern = Pattern.compile(Pattern.quote(query), Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(text);
            Highlighter.HighlightPainter painter = new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW);

            while (matcher.find()) {
                highlighter.addHighlight(matcher.start(), matcher.end(), painter);
            }
        } catch (Exception ex) {}
    }

    private void replaceOne(String target, String replacement) {
        EditorTab tab = getActiveTab();
        if (tab == null || target.isEmpty()) return;

        String text = tab.textArea.getText();
        Pattern pattern = Pattern.compile(Pattern.quote(target), Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            tab.textArea.replaceRange(replacement, matcher.start(), matcher.end());
            highlightText(target);
        }
    }

    private void replaceAll(String target, String replacement) {
        EditorTab tab = getActiveTab();
        if (tab == null || target.isEmpty()) return;

        String text = tab.textArea.getText();
        String updatedText = text.replaceAll("(?i)" + Pattern.quote(target), replacement);
        tab.textArea.setText(updatedText);
        highlightText(replacement);
    }

    private void updateFontSize(int change) {
        fontSize += change;
        if (fontSize < 8) fontSize = 8;
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            JScrollPane sp = (JScrollPane) tabbedPane.getComponentAt(i);
            JTextArea ta = (JTextArea) sp.getViewport().getView();
            ta.setFont(new Font("Consolas", Font.PLAIN, fontSize));
        }
    }

    private void deleteCurrentLine() {
        EditorTab tab = getActiveTab();
        if (tab == null) return;

        try {
            int offset = tab.textArea.getCaretPosition();
            int line = tab.textArea.getLineOfOffset(offset);
            int start = tab.textArea.getLineStartOffset(line);
            int end = tab.textArea.getLineEndOffset(line);
            tab.textArea.getDocument().remove(start, end - start);
        } catch (Exception ex) {}
    }

    private void saveFile(boolean saveAs) {
        EditorTab tab = getActiveTab();
        if (tab == null) return;

        if (saveAs || tab.currentFile == null) {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                tab.currentFile = fc.getSelectedFile();
            } else return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tab.currentFile))) {
            tab.textArea.write(writer);
            tab.isModified = false;

            int idx = tabbedPane.getSelectedIndex();
            tabbedPane.setTitleAt(idx, tab.currentFile.getName());

            JPanel pnlHeader = (JPanel) tabbedPane.getTabComponentAt(idx);
            JLabel lblTitle = (JLabel) pnlHeader.getComponent(0);
            lblTitle.setText(tab.currentFile.getName() + "  ");

            updateStatusBar();
        } catch (Exception ex) {}
    }

    private void openFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fc.getSelectedFile();
            EditorTab newTab = new EditorTab();
            newTab.currentFile = selectedFile;

            try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
                newTab.textArea.read(reader, null);
                newTab.isModified = false;
                addNewTab(selectedFile.getName(), newTab);
                updateStatusBar();
            } catch (Exception ex) {}
        }
    }

    
    // 7. MAIN METHOD
    
    public static void main(String[] args) {
        new MicroPadEngine();
    }
}