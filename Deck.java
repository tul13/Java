import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {

    private final List<String> cards = new ArrayList<>();

    // Конструктор: создаём колоду из 36 карт (6–Туз)
    public Deck() {
        String[] suits = {"Пики", "Трефы", "Бубны", "Черви"};
        String[] ranks = {"6", "7", "8", "9", "10", "Валет", "Дама", "Король", "Туз"};
        for (String suit : suits) {
            for (String rank : ranks) {
                cards.add(rank + " " + suit);
            }
        }
    }

    // Перетасовка
    public void shuffle() {
        Collections.shuffle(cards);
    }

    // Сдача одной карты: карта уходит из колоды и возвращается вызывающему
    public String deal() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Колода пуста");
        }
        return cards.remove(cards.size() - 1);
    }

    // Сдача нескольких карт в стороннюю структуру
    public List<String> deal(int count) {
        if (count < 0 || count > cards.size()) {
            throw new IllegalArgumentException("Неверное количество карт: " + count);
        }
        List<String> hand = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            hand.add(deal());
        }
        return hand;
    }

    // Возврат карты в колоду с контролем дублирования.
    // true — добавлена, false — такая карта уже есть в колоде.
    public boolean returnCard(String card) {
        if (cards.contains(card)) {
            return false;
        }
        cards.add(card);
        return true;
    }

    public boolean contains(String card) {
        return cards.contains(card);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    @Override
    public String toString() {
        return "Колода (" + cards.size() + " карт): " + cards;
    }

    // ==================== MAIN ====================
    public static void main(String[] args) {
        Deck deck = new Deck();
        System.out.println("Создана колода: " + deck.size() + " карт");

        deck.shuffle();
        System.out.println("Колода перетасована.");

        // Сдача одной карты
        String one = deck.deal();
        System.out.println("Сдана одна карта: " + one);
        System.out.println("В колоде осталось: " + deck.size());
        System.out.println("Эта карта всё ещё в колоде? " + deck.contains(one));

        // Сдача нескольких карт в руку
        List<String> hand = deck.deal(3);
        System.out.println("Рука игрока: " + hand);
        System.out.println("В колоде осталось: " + deck.size());

        // Возврат карты
        boolean ok = deck.returnCard(one);
        System.out.println("Возврат '" + one + "': " + ok + ", в колоде: " + deck.size());

        // Повторный возврат той же карты (дубликат)
        boolean dup = deck.returnCard(one);
        System.out.println("Повторный возврат '" + one + "': " + dup + ", в колоде: " + deck.size());
    }
}