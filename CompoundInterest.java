import java.util.Scanner;

public class CompoundInterest {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Сложный процент ===");
        System.out.println("1 - Прямой расчёт (найти итоговую сумму)");
        System.out.println("2 - Обратный расчёт (найти процент)");
        System.out.print("Выберите режим: ");
        int mode = scanner.nextInt();

        if (mode == 1) {
            directCalculation(scanner);
        } else if (mode == 2) {
            reverseCalculation(scanner);
        } else {
            System.out.println("Неверный режим.");
        }

        scanner.close();
    }

    /** Прямой расчёт: S = P * (1 + r)^n */
    private static void directCalculation(Scanner scanner) {
        System.out.print("Введите начальную сумму (Число): ");
        double principal = scanner.nextDouble();

        System.out.print("Введите процент за период (например, 5 для 5%): ");
        double percent = scanner.nextDouble();

        System.out.print("Введите количество периодов: ");
        int periods = scanner.nextInt();

        if (periods < 0) {
            System.out.println("Количество периодов не может быть отрицательным.");
            return;
        }

        double rate = percent / 100.0;
        double finalAmount = principal * Math.pow(1 + rate, periods);

        System.out.printf("Итоговая сумма через %d периодов: %.2f%n",
                periods, finalAmount);
        System.out.printf("Прибыль: %.2f%n", finalAmount - principal);
    }

    /** Обратный расчёт: r = (S / P)^(1/n) - 1 */
    private static void reverseCalculation(Scanner scanner) {
        System.out.print("Введите начальную сумму (Число 1): ");
        double principal = scanner.nextDouble();

        System.out.print("Введите конечную сумму (Число 2): ");
        double finalAmount = scanner.nextDouble();

        System.out.print("Введите количество периодов (N): ");
        int periods = scanner.nextInt();

        if (principal <= 0 || finalAmount <= 0) {
            System.out.println("Суммы должны быть положительными.");
            return;
        }
        if (periods <= 0) {
            System.out.println("Количество периодов должно быть больше 0.");
            return;
        }

        double rate = Math.pow(finalAmount / principal, 1.0 / periods) - 1;
        double percent = rate * 100;

        System.out.printf("Требуемый процент за период: %.4f%%%n", percent);
        System.out.printf("Проверка: %.2f * (1 + %.4f%%)^%d = %.2f%n",
                principal, percent, periods,
                principal * Math.pow(1 + rate, periods));
    }
}