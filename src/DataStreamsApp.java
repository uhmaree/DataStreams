import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreamsApp extends JFrame {
    private final JTextArea originalArea = new JTextArea();
    private final JTextArea filteredArea = new JTextArea();
    private final JTextField searchField = new JTextField();

    private final JButton loadBtn = new JButton("Load File");
    private final JButton searchBtn = new JButton("Search");
    private final JButton quitBtn = new JButton("Quit");

    private Path currentFilePath = null;

    public DataStreamsApp() {
        super("Java Data Streams - Line Filter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        originalArea.setEditable(false);
        filteredArea.setEditable(false);
        originalArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        filteredArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        topPanel.add(new JLabel("Search string:"), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(loadBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(quitBtn);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(originalArea), new JScrollPane(filteredArea));
        splitPane.setDividerLocation(0.5);
        splitPane.setResizeWeight(0.5);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        loadBtn.addActionListener(this::onLoadFile);
        searchBtn.addActionListener(this::onSearch);
        quitBtn.addActionListener(e -> System.exit(0));

        searchBtn.setEnabled(false);
    }

    private void onLoadFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            currentFilePath = chooser.getSelectedFile().toPath();
            setTitle("Java Data Streams - " + currentFilePath.getFileName());

            try {
                List<String> lines = Files.readAllLines(currentFilePath);
                originalArea.setText(String.join("\n", lines));
                filteredArea.setText("");
                searchBtn.setEnabled(true);
            } catch (IOException ex) {
                showError("Failed to load file: " + ex.getMessage());
                searchBtn.setEnabled(false);
            }
        }
    }

    private void onSearch(ActionEvent e) {
        if (currentFilePath == null) {
            showInfo("Please load a file first.");
            return;
        }
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            showInfo("Enter a non-empty search string.");
            return;
        }
        try (Stream<String> lines = Files.lines(currentFilePath)) {
            List<String> matches = lines
                    .filter(line -> line.contains(query))  // lambda filter
                    .collect(Collectors.toList());

            filteredArea.setText(matches.isEmpty()
                    ? "(No matching lines found.)"
                    : String.join("\n", matches));
        } catch (IOException ex) {
            showError("Failed to search file: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DataStreamsApp().setVisible(true));
    }
}