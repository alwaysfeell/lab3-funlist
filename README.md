# Lab 3 — FunList: Immutable Functional List in Java

Лабораторна робота № 3: Незмінюваний функціональний список цілих чисел на Java 21 з повною Javadoc-документацією та модульними тестами.

## Системні вимоги

- **Java Development Kit (JDK):** 21 або новіша
- **Apache Maven:** 3.9+

## Збірка, тести та генерація документації

```bash
# Компіляція та виконання модульних тестів
mvn clean test

# Генерація Javadoc документації
mvn javadoc:javadoc
```

Згенерована документація доступна у `target/reports/apidocs/index.html`
(maven-javadoc-plugin 3.12.0 записує її саме туди, а не в `target/site/apidocs`).

## Архітектура та публічний API

Проєкт реалізує патерн функціонального зв'язаного списку на основі Java sealed-класів:

- **`FunList`** (абстрактний sealed-клас) — визначає базовий інтерфейс незмінюваного списку:
  - `boolean isEmpty()` — перевіряє, чи є список порожнім.
  - `int head()` — повертає перший елемент (кидає `NoSuchElementException`, якщо список порожній).
  - `FunList tail()` — повертає хвіст списку без першого елемента (кидає `NoSuchElementException`, якщо список порожній).
  - `FunList append(FunList other)` — об'єднує поточний список з іншим (вимагає не-null `other`, кидає `NullPointerException`).
  - `FunList insertInOrder(int value)` — вставляє значення у відсортований список.
  - `FunList sort()` — сортує список за неспаданням.
  - `String toString()` — повертає текстове подання у форматі `(1 2 3)`.

- **`Empty`** (final клас) — представляє порожній список. Реалізований як Singleton через метод `Empty.instance()`.
- **`Cons`** (final клас) — представляє непорожній список, що складається з голови (`int head`) та хвоста (`FunList tail`).

### Особливості безпеки та імутабельності (Immutability)

- Усі екземпляри `FunList` є **незмінюваними** (immutable).
- Будь-які модифікуючі операції (`append`, `sort`, `insertInOrder`) повертають новий об'єкт списку, залишаючи оригінальний незмінним.
- Нульові посилання в параметрах методів та конструкторів заборонені (викликають `NullPointerException`).

### Обмеження

Операції реалізовані рекурсивно, тому на дуже довгих списках (десятки тисяч елементів)
можливий `StackOverflowError`.

## Приклад використання

```java
import ua.edu.sumdu.reengineering.lab3.Cons;
import ua.edu.sumdu.reengineering.lab3.FunList;

public class Main {
    public static void main(String[] args) {
        FunList list = new Cons(3, new Cons(1, new Cons(2)));
        System.out.println(list);          // Виведе: (3 1 2)
        System.out.println(list.sort());   // Виведе: (1 2 3)
        System.out.println(list);          // Виведе: (3 1 2) — початковий список не змінився
    }
}
```

## AI-assisted workflow

Базову реалізацію і перші 6 тестів написано вручну і зафіксовано комітом `BEFORE_AI`.
Після цього використано Gemini CLI в чотирьох логічних ролях, кожна в окремій сесії:

1. **Code Review Agent** — аналіз `src/main/java` без зміни файлів.
2. **Test Agent** — 4 нові JUnit-тести, змінювати можна лише `src/test/java`.
3. **Documentation Agent** — перевірка Javadoc і README, логіка коду не змінюється.
4. **Verification Agent** — `mvn clean test`, `mvn javadoc:javadoc`, перевірка репозиторію.

Правила агента — у `GEMINI.md`, виключені з контексту файли — у `.geminiignore`.
Хід роботи, прийняті й відхилені пропозиції — у `AI_LOG.md`.

> **Увага.** Код і тести, запропоновані AI, не приймаються без перевірки: кожну зміну
> переглянуто через `git diff`, перевірено тестами (`mvn clean test`) і пояснено автором.
> API-ключі та інші секрети не зберігаються в репозиторії.
