import java.util.Scanner;

public class LeapYear {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.print("Введите год: ");
            String input = scanner.nextLine().trim();

            int year = parseYear(input);   // может выбросить исключение

            if (isLeapYear(year)) {
                System.out.println("Год " + year + " - високосный.");
            } else {
                System.out.println("Год " + year + " - не високосный.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введено не целое число (" + e.getMessage() + ").");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    /**
     * Преобразует строку в год и проверяет корректность диапазона.
     * Бросает исключение при неверных данных.
     */
    private static int parseYear(String input) {
        if (input.isEmpty()) {
            throw new IllegalArgumentException("пустой ввод");
        }

        int year;
        try {
            year = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("'" + input + "' не является целым числом");
        }

        if (year < 1) {
            throw new IllegalArgumentException("год должен быть положительным числом, получено: " + year);
        }
        if (year > 9999) {
            throw new IllegalArgumentException("год должен быть в диапазоне 1..9999, получено: " + year);
        }

        return year;
    }

    /** Проверка на високосность. */
    private static boolean isLeapYear(int year) {
        return (year % 400 == 0) || (year % 4 == 0 && year % 100 != 0);
    }
}