import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class FileCompressor {

    public static void main(String[] args) throws IOException {
        Path source = Path.of("source.txt");
        Path compressed = Path.of("compressed.txt");
        Path restored = Path.of("restored.txt");

        if (!Files.exists(source)) {
            Files.write(source, List.of(
                    "строка 1",
                    "строка 2",
                    "строка 1",
                    "строка 3",
                    "строка 2",
                    "строка 1",
                    "строка 4"
            ));
        }

        compress(source, compressed);
        System.out.println("=== Сжатый файл ===");
        Files.readAllLines(compressed).forEach(System.out::println);

        decompress(compressed, restored);
        System.out.println("\n=== Восстановленный файл ===");
        Files.readAllLines(restored).forEach(System.out::println);

        boolean same = Files.readAllLines(source).equals(Files.readAllLines(restored));
        System.out.println("\nСовпадает с исходным: " + same);
    }

    /**
     * Сжатие.
     * Формат сжатого файла:
     *   <уникальные строки>
     *   # META:<кол-во>:<позиция=индекс>,<позиция=индекс>,...
     *
     * где индекс — это номер строки в списке уникальных строк (с 0),
     * которую нужно вернуть на данную позицию при восстановлении.
     */
    public static void compress(Path source, Path target) throws IOException {
        List<String> lines = Files.readAllLines(source);

        List<String> unique = new ArrayList<>();
        List<String> dupLog = new ArrayList<>(); // строки вида "2=0"

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int index = unique.indexOf(line); // есть ли уже такая строка?

            if (index == -1) {
                unique.add(line);              // новая — добавляем
            } else {
                dupLog.add(i + "=" + index);   // дубликат — записываем позицию и индекс
            }
        }

        unique.add("# META:" + dupLog.size() + ":" + String.join(",", dupLog));
        Files.write(target, unique);
    }

    /**
     * Восстановление:
     * читаем уникальные строки + пары позиция=индекс,
     * собираем полную последовательность.
     */
    public static void decompress(Path compressed, Path target) throws IOException {
        List<String> lines = Files.readAllLines(compressed);

        // Последняя строка — мета
        String meta = lines.remove(lines.size() - 1);
        String[] parts = meta.split(":", 3); // "# META", "3", "2=0,4=1,5=1"

        Map<Integer, Integer> dupMap = new HashMap<>();
        if (parts.length == 3 && !parts[2].isEmpty()) {
            for (String pair : parts[2].split(",")) {
                String[] kv = pair.split("=");
                dupMap.put(Integer.parseInt(kv[0]), Integer.parseInt(kv[1]));
            }
        }

        int total = lines.size() + dupMap.size();
        List<String> restored = new ArrayList<>(Collections.nCopies(total, ""));

        int uniquePtr = 0;
        for (int pos = 0; pos < total; pos++) {
            if (dupMap.containsKey(pos)) {
                // позиция дубликата: берём строку из unique по сохранённому индексу
                restored.set(pos, lines.get(dupMap.get(pos)));
            } else {
                // уникальная строка идёт по порядку
                restored.set(pos, lines.get(uniquePtr++));
            }
        }

        Files.write(target, restored);
    }
}