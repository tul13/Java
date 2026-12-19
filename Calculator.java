import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Calculator extends JFrame {

    private final JTextField display = new JTextField("0");
    private double firstOperand = 0;
    private String pendingOp = null;   // "+", "-", "*", "/"
    private boolean startNewNumber = true; // ждём ввод нового числа

    public Calculator() {
        setTitle("Калькулятор");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(320, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // Поле вывода
        display.setFont(new Font("Arial", Font.BOLD, 32));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        add(display, BorderLayout.NORTH);

        // Панель кнопок 4x4
        JPanel buttons = new JPanel(new GridLayout(4, 4, 5, 5));
        String[] labels = {
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "C", "0", "=", "+"
        };

        for (String label : labels) {
            JButton btn = new JButton(label);
            btn.setFont(new Font("Arial", Font.BOLD, 22));
            btn.addActionListener(new ButtonListener());
            buttons.add(btn);
        }

        add(buttons, BorderLayout.CENTER);
        setVisible(true);
    }

    private class ButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String cmd = e.getActionCommand();

            switch (cmd) {
                case "C":
                    display.setText("0");
                    firstOperand = 0;
                    pendingOp = null;
                    startNewNumber = true;
                    break;

                case "+":
                case "-":
                case "*":
                case "/":
                    firstOperand = Double.parseDouble(display.getText());
                    pendingOp = cmd;
                    startNewNumber = true;
                    break;

                case "=":
                    if (pendingOp != null) {
                        double second = Double.parseDouble(display.getText());
                        double result = compute(firstOperand, second, pendingOp);
                        display.setText(format(result));
                        pendingOp = null;
                        startNewNumber = true;
                    }
                    break;

                default: // цифра
                    if (startNewNumber) {
                        display.setText(cmd);
                        startNewNumber = false;
                    } else {
                        display.setText(display.getText() + cmd);
                    }
                    break;
            }
        }
    }

    private double compute(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) {
                    JOptionPane.showMessageDialog(this, "Деление на ноль!", "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    return 0;
                }
                return a / b;
            default: return b;
        }
    }

    private String format(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    public static void main(String[] args) {
        // Запуск в потоке событий Swing
        SwingUtilities.invokeLater(Calculator::new);
    }
}