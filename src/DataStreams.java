import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreams extends JFrame {

    private JTextArea originalArea;
    private JTextArea filteredArea;
    private JTextField searchField;
    private JButton loadBtn, searchBtn, quitBtn;
    private JLabel fileLabel;
    private Path loadedFilePath = null;

    public DataStreams() {
        setTitle("Java Data Streams - File Search");
        setSize(900, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ── TOP PANEL (load + search controls) ──
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.setBackground(new Color(40, 44, 52));

        loadBtn   = makeButton("Load File",   new Color(70, 130, 180));
        searchBtn = makeButton("Search",      new Color(60, 160, 90));
        quitBtn   = makeButton("Quit",        new Color(180, 70, 70));
        searchBtn.setEnabled(false);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setToolTipText("Enter search string");

        fileLabel = new JLabel("No file loaded");
        fileLabel.setForeground(Color.LIGHT_GRAY);
        fileLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        topPanel.add(loadBtn);
        topPanel.add(new JLabel("  Search:") {{ setForeground(Color.WHITE); }});
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(quitBtn);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(fileLabel);

        // ── CENTER: two side-by-side text areas ──
        originalArea = makeTextArea();
        filteredArea = makeTextArea();

        JScrollPane leftScroll  = new JScrollPane(originalArea);
        JScrollPane rightScroll = new JScrollPane(filteredArea);

        // Sync vertical scrolling
        leftScroll.getVerticalScrollBar().setModel(rightScroll.getVerticalScrollBar().getModel());

        JPanel leftPanel  = labeledPanel("Original File", leftScroll);
        JPanel rightPanel = labeledPanel("Filtered Results", rightScroll);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.5);
        splitPane.setDividerLocation(440);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        // ── ACTIONS ──
        loadBtn.addActionListener(e -> loadFile());
        searchBtn.addActionListener(e -> searchFile());
        quitBtn.addActionListener(e -> System.exit(0));

        // Allow pressing Enter in search field to trigger search
        searchField.addActionListener(e -> { if (searchBtn.isEnabled()) searchFile(); });

        getContentPane().setBackground(new Color(40, 44, 52));
        setVisible(true);
    }

    private void loadFile() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        loadedFilePath = fc.getSelectedFile().toPath();
        filteredArea.setText("");

        try (Stream<String> lines = Files.lines(loadedFilePath)) {
            String content = lines.collect(Collectors.joining("\n"));
            originalArea.setText(content);
            originalArea.setCaretPosition(0);
            fileLabel.setText("File: " + loadedFilePath.getFileName());
            searchBtn.setEnabled(true);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchFile() {
        String searchStr = searchField.getText().trim();
        if (searchStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a search string.", "No Search Term", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Stream<String> lines = Files.lines(loadedFilePath)) {
            List<String> results = lines
                    .filter(line -> line.toLowerCase().contains(searchStr.toLowerCase()))
                    .collect(Collectors.toList());

            if (results.isEmpty()) {
                filteredArea.setText("  No matches found for: \"" + searchStr + "\"");
            } else {
                filteredArea.setText(String.join("\n", results));
            }
            filteredArea.setCaretPosition(0);

            setTitle("Java Data Streams  —  " + results.size() + " match(es) for \"" + searchStr + "\"");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return btn;
    }

    private JTextArea makeTextArea() {
        JTextArea ta = new JTextArea();
        ta.setFont(new Font("Consolas", Font.PLAIN, 12));
        ta.setEditable(false);
        ta.setBackground(new Color(30, 30, 30));
        ta.setForeground(new Color(220, 220, 220));
        ta.setMargin(new Insets(6, 8, 6, 8));
        ta.setLineWrap(false);
        return ta;
    }

    private JPanel labeledPanel(String title, JScrollPane scroll) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(new Color(40, 44, 52));
        JLabel label = new JLabel("  " + title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(180, 210, 255));
        label.setOpaque(true);
        label.setBackground(new Color(30, 30, 40));
        label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(label, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DataStreams::new);
    }
}