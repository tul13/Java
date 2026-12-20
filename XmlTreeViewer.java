import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XmlTreeViewer extends JFrame {

    private final DefaultTreeModel treeModel =
            new DefaultTreeModel(new DefaultMutableTreeNode("XML"));
    private final JTree tree = new JTree(treeModel);

    public XmlTreeViewer() {
        setTitle("XML → JTree");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Кнопка выбора файла
        JButton openBtn = new JButton("Открыть XML...");
        openBtn.addActionListener(e -> chooseFile());
        add(openBtn, BorderLayout.NORTH);

        // Дерево в скролле
        tree.setRootVisible(true);
        tree.setShowsRootHandles(true);
        add(new JScrollPane(tree), BorderLayout.CENTER);

        // Разворачиваем всё
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }

        setVisible(true);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите XML-файл");
        int res = chooser.showOpenDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try {
            Document doc = parse(file);
            DefaultMutableTreeNode root = buildTree(doc.getDocumentElement());
            treeModel.setRoot(root);
            // развернуть дерево
            for (int i = 0; i < tree.getRowCount(); i++) {
                tree.expandRow(i);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка чтения XML:\n" + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Парсинг XML в DOM */
    private Document parse(File file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setIgnoringComments(true);
        factory.setIgnoringElementContentWhitespace(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(file);
    }

    /** Рекурсивное построение узлов JTree из DOM */
    private DefaultMutableTreeNode buildTree(Element element) {
        // Узел называется именем тега
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(element.getTagName());

        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);

            if (child.getNodeType() == Node.ELEMENT_NODE) {
                // вложенный тег — рекурсия
                node.add(buildTree((Element) child));
            } else if (child.getNodeType() == Node.TEXT_NODE) {
                String text = child.getNodeValue().trim();
                if (!text.isEmpty()) {
                    // текст внутри тега — лист
                    node.add(new DefaultMutableTreeNode(text));
                }
            }
        }
        return node;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(XmlTreeViewer::new);
    }
}