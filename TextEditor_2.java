import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;

public class TextEditor_2 extends JFrame {

    private final JTextArea textArea = new JTextArea();
    private final JFileChooser fileChooser = new JFileChooser();
    private File currentFile = null;
    private volatile boolean checking = false; // защита от параллельных проверок

    // Словарь неправильных -> правильных слов
    private static final Map<String, String> DICTIONARY = Map.of(
            "телефон", "телефон",
            "програма", "программа",
            "компютер", "компьютер",
            "магазин", "магазин",
            "алгаритм", "алгоритм",
            "програмирование", "программирование"
    );

    public TextEditor_2() {
        setTitle("Текстовый редактор");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        setJMenuBar(createMenuBar());

        // Автозамена по нажатию пробела
        textArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    startCheckInBackground();
                }
            }
        });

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

    /** Открытие текстового файла */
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

    /** Сохранение в текущий файл */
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

    /**
     * Запускает проверку и автозамену в отдельном потоке,
     * чтобы не блокировать интерфейс и ввод пользователя.
     */
    private void startCheckInBackground() {
        if (checking) return;
        checking = true;

        // Отдельный поток (не EDT)
        Thread worker = new Thread(() -> {
            try {
                // Небольшая задержка, чтобы пробел успел вставиться в текст
                Thread.sleep(10);

                // Копируем текст в локальную переменную
                final String source = textArea.getText();
                final String corrected = correctWords(source);

                if (!source.equals(corrected)) {
                    // Изменения в JTextArea нужно делать в EDT
                    SwingUtilities.invokeLater(() -> {
                        int caret = textArea.getCaretPosition();
                        textArea.setText(corrected);
                        textArea.setCaretPosition(Math.min(caret, textArea.getText().length()));
                    });
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                checking = false;
            }
        }, "word-checker");

        worker.setDaemon(true);
        worker.start();
    }

    /** Заменяет неправильные слова на правильные (по словарю). */
    private String correctWords(String text) {
        // Разбиваем на слова, сохраняя пробелы и знаки
        Pattern pattern = Pattern.compile("[\\p{L}]+");
        Matcher matcher = pattern.matcher(text);

        StringBuilder result = new StringBuilder();
        int lastEnd = 0;

        while (matcher.find()) {
            result.append(text, lastEnd, matcher.start()); // текст до слова
            String word = matcher.group();
            String replacement = findReplacement(word);
            result.append(replacement != null ? replacement : word);
            lastEnd = matcher.end();
        }
        result.append(text.substring(lastEnd));
        return result.toString();
    }

    /** Ищет замену с учётом регистра и окончаний (простая реализация). */
    private String findReplacement(String word) {
        String lower = word.toLowerCase();
        String replacement = DICTIONARY.get(lower);
        if (replacement == null) return null;

        // Сохраняем заглавную букву, если она была
        if (Character.isUpperCase(word.charAt(0))) {
            replacement = Character.toUpperCase(replacement.charAt(0)) + replacement.substring(1);
        }
        return replacement;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TextEditor_2::new);
    }
}