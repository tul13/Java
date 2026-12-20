import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.*;

public class TextEditor extends JFrame {

    private final JTextArea textArea = new JTextArea();
    private final JFileChooser fileChooser = new JFileChooser();
    private File currentFile = null;

    public TextEditor() {
        setTitle("Текстовый редактор");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Текстовая область с прокруткой
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Меню
        setJMenuBar(createMenuBar());

        setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        JMenuItem openItem = new JMenuItem("Открыть...");
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        openItem.addActionListener(this::openFile);

        JMenuItem saveItem = new JMenuItem("Сохранить");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(this::saveFile);

        JMenuItem saveAsItem = new JMenuItem("Сохранить как...");
        saveAsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
                KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
        saveAsItem.addActionListener(this::saveFileAs);

        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    /** Открытие текстового файла и загрузка в JTextArea */
    private void openFile(ActionEvent e) {
        int result = fileChooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            textArea.setText(content);
            currentFile = file;
            setTitle("Текстовый редактор — " + file.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось открыть файл:\n" + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Сохранение в текущий файл (если он выбран), иначе — "Сохранить как" */
    private void saveFile(ActionEvent e) {
        if (currentFile == null) {
            saveFileAs(e);
        } else {
            writeToFile(currentFile);
        }
    }

    /** Сохранение с выбором файла */
    private void saveFileAs(ActionEvent e) {
        int result = fileChooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        writeToFile(file);
    }

    /** Запись содержимого JTextArea в файл */
    private void writeToFile(File file) {
        try {
            Files.writeString(file.toPath(), textArea.getText(), StandardCharsets.UTF_8);
            currentFile = file;
            setTitle("Текстовый редактор — " + file.getName());
            JOptionPane.showMessageDialog(this, "Файл сохранён: " + file.getName(),
                    "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось сохранить файл:\n" + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TextEditor::new);
    }
}