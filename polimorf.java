import java.util.*;
import java.lang.*;
import java.io.*;

// ===== ПОЛЬЗА: один вызов — разное поведение, без if/else =====
class Animal {
    void speak() { System.out.println("..."); }
}

class Dog extends Animal {
    @Override void speak() { System.out.println("Гав"); }
}

class Cat extends Animal {
    @Override void speak() { System.out.println("Мяу"); }
}

// ===== ВРЕД: instanceof-лестница вместо полиморфизма =====
class BadLog {
    void log(Object o) {
        if (o instanceof String s)       System.out.println("str: " + s);
        else if (o instanceof Integer i) System.out.println("int: " + i);
        else                             System.out.println("obj: " + o);
        // каждый новый тип = правка этого метода
    }
}

public class Main {
    public static void main(String[] args) {
        // ПОЛЬЗА: массив Animal — а ведёт себя по-разному
        Animal[] animals = { new Dog(), new Cat(), new Animal() };
        for (Animal a : animals) a.speak();             // Гав / Мяу / ...

        // ВРЕД: каждый новый тип требует правки BadLog
        BadLog log = new BadLog();
        log.log("hi");                                  // str: hi
        log.log(42);                                    // int: 42
    }
}
