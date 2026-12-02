# Lab 3 — FunList: Java + Javadoc + JUnit

Лабораторна робота № 3 

## Вимоги

- JDK 21
- Apache Maven 3.9+

## Збірка і тести

```
mvn clean test
```

## Javadoc

```
mvn javadoc:javadoc
```

Документація генерується в `target/site/apidocs/index.html`.

## Структура

- `FunList` — абстрактний sealed-клас списку: `isEmpty()`, `head()`, `tail()`,
  `append()`, `insertInOrder()`, `sort()`, `toString()`.
- `Empty` — порожній список, Singleton (`Empty.instance()`).
- `Cons` — непорожній список: голова + хвіст.

Усі операції повертають нові списки і не змінюють вхідні.

## Приклад

```java
FunList list = new Cons(3, new Cons(1, new Cons(2)));
System.out.println(list);          // (3 1 2)
System.out.println(list.sort());   // (1 2 3)
System.out.println(list);          // (3 1 2) — вихідний список не змінився
```
