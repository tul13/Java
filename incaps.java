import java.util.*;
import java.lang.*;
import java.io.*;


class Account {  //Польза: защищает данные объекта от некорректных изменений
    
    private int balance;

    public Account(int x) {
        if (x < 0) throw new IllegalArgumentException("баланс < 0");
        balance = x;
    }

    public int getBalance() { return balance; }

    public void deposit(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("сумма <= 0");
        balance += amount;
    }

    public void withdraw(int amount) {
        if (amount <= 0 || amount > balance)
            throw new IllegalStateException("нельзя снять " + amount);
        balance -= amount;
    }
}




class Point {  //Вред: добавляет избыточный код
    
    private int x;
    
    int getX() { return x; }
    
    void setX(int x) { this.x = x; }
}


