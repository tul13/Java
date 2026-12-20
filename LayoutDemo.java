import java.awt.*;
import javax.swing.*;

public class LayoutDemo extends JFrame {

    public LayoutDemo() {
        super("Демонстрация BorderLayout и FlowLayout");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);

        // JFrame по умолчанию использует BorderLayout — зададим явно
        setLayout(new BorderLayout(10, 10));

        // Север: заголовок
        JLabel header = new JLabel("JFrame → BorderLayout", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(header, BorderLayout.NORTH);

        // Центр: JPanel с FlowLayout
        JPanel flowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        flowPanel.setBorder(BorderFactory.createTitledBorder("JPanel → FlowLayout"));

        for (int i = 1; i <= 10; i++) {
            flowPanel.add(new JButton("Кнопка " + i));
        }
        add(flowPanel, BorderLayout.CENTER);

        // Юг: подсказка
        JLabel footer = new JLabel("Измените размер окна — кнопки в FlowLayout переносятся",
                SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(footer, BorderLayout.SOUTH);

        // Запад / Восток — для наглядности BorderLayout
        add(new JButton("Запад"), BorderLayout.WEST);
        add(new JButton("Восток"), BorderLayout.EAST);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LayoutDemo::new);
    }
}