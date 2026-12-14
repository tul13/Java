import java.util.*;
import java.lang.*;
import java.io.*;


// ===== ПОЛЬЗА: наследование убирает дублирование, когда есть реальное "is-a" =====
abstract class Shape {
    // Общая логика для всех фигур — не копируем в каждый класс
    protected abstract double area();

    public String describe() {          // шаблонный метод: общий для всех
        return getClass().getSimpleName() + " с площадью " + String.format("%.1f", area());
    }
}



class Circle extends Shape {                            // Circle IS-A Shape — наследование уместно
    
    private final double r;
    
    Circle(double r) { this.r = r; }
    
    @Override protected double area() { return Math.PI * r * r; }
}



class Square extends Shape {                            // Square IS-A Shape — тоже уместно
    
    private final double a;
    
    Square(double a) { this.a = a; }
    
    @Override protected double area() { return a * a; }
}



// ===== ВРЕД: наследование ради переиспользования кода, а не ради "is-a" =====
// Плохо: класс Stack НАСЛЕДУЕТ ArrayList — но Stack НЕ ЯВЛЯЕТСЯ списком.
// Наружу торчат add(index, e), remove(int) и прочее, что ломает инвариант стека.
class BadStack extends java.util.ArrayList<Integer> {
    
    public void push(int x) { add(x); }
    
    public int pop() { return remove(size() - 1); }
    // ❌ Снаружи можно сделать stack.add(0, 999) и stack.remove(0) — и это уже не стек.
}



// Правильно: композиция — Stack СОДЕРЖИТ список, но не раскрывает его API.
class GoodStack {
    
    private final java.util.ArrayList<Integer> data = new java.util.ArrayList<>();
    
    public void push(int x) { data.add(x); }
    
    public int pop() { return data.remove(data.size() - 1); }
    
    public int size() { return data.size(); }
    // ✔ Наружу видны только push/pop/size — инвариант стека соблюдён.
}


