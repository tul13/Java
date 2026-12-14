import java.util.*;
import java.lang.*;
import java.io.*;

// ===== КОМПОЗИЦИЯ: часть не может жить без целого =====
// Двигатель создаётся ВНУТРИ Car и умирает вместе с ним.
// Снаружи его не достать — сильная связь ("владеет").
class Engine {
    void start() { System.out.println("Двигатель завёлся"); }
}

class Car {
    private final Engine engine = new Engine();   // ← создаём сами, внутри

    void drive() {
        engine.start();                           // используем свой двигатель
        System.out.println("Машина едет");
    }
    // Нет метода getEngine() — двигатель не «выдаётся» наружу.
}

// ===== АГРЕГАЦИЯ: часть живёт отдельно и может принадлежать другому =====
// Студент приходит СНАРУЖИ. Университет лишь ссылается на него.
// Студент может существовать без университета — слабая связь ("содержит").
class Student {
    final String name;
    Student(String name) { this.name = name; }
}

class University {
    private final List<Student> students = new ArrayList<>();

    void add(Student s) { students.add(s); }      // ← объект приходит извне

    void show() {
        for (Student s : students) System.out.println("Студент: " + s.name);
    }
    // Студенты живут и после закрытия университета.
}

public class Main {
    public static void main(String[] args) {
        // КОМПОЗИЦИЯ: двигатель неотделим от машины
        Car car = new Car();
        car.drive();                              // двигатель создан вместе с машиной
        // car.getEngine() — нет такого метода: двигатель не «одалживается»

        // АГРЕГАЦИЯ: студенты созданы отдельно и живут своей жизнью
        Student anya = new Student("Аня");
        Student borya = new Student("Боря");

        University uni = new University();
        uni.add(anya);                            // университет лишь ссылается
        uni.add(borya);
        uni.show();

        // Университет можно «выбросить», а студенты останутся:
        uni = null;
        System.out.println("Всё ещё существует: " + anya.name);   // Аня
    }
}
