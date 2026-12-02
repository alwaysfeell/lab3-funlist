package ua.edu.sumdu.reengineering.lab3;

/**
 * Незмінюваний навчальний список цілих чисел.
 *
 * <p>Список або порожній ({@link Empty}), або складається з голови і хвоста
 * ({@link Cons}), де хвіст знову є {@code FunList}. Після створення список
 * не змінюється: усі операції, що «змінюють» список, повертають новий об'єкт.
 *
 * <p>Обмеження: операції {@link #append(FunList)}, {@link #insertInOrder(int)},
 * {@link #sort()} і {@link #toString()} реалізовані рекурсивно, тому на дуже
 * довгих списках (десятки тисяч елементів) вони можуть завершитися
 * {@link StackOverflowError}.
 *
 * @author Косілов Владислав
 * @since 2026
 */
public abstract sealed class FunList permits Empty, Cons {

    /**
     * Конструктор для підкласів {@link Empty} і {@link Cons}.
     */
    protected FunList() {
    }

    /**
     * Перевіряє, чи список порожній.
     *
     * @return {@code true}, якщо список не містить елементів
     */
    public abstract boolean isEmpty();

    /**
     * Повертає перший елемент списку.
     *
     * @return перший елемент
     * @throws java.util.NoSuchElementException якщо список порожній
     */
    public abstract int head();

    /**
     * Повертає список без першого елемента.
     *
     * @return хвіст списку; для списку з одного елемента — {@link Empty#instance()}
     * @throws java.util.NoSuchElementException якщо список порожній
     */
    public abstract FunList tail();

    /**
     * Повертає новий список, що містить елементи поточного списку,
     * після яких розташовані елементи {@code other}.
     *
     * @param other список, який потрібно додати; не {@code null}
     * @return новий список; поточний список і {@code other} не змінюються
     * @throws NullPointerException якщо {@code other == null}
     */
    public abstract FunList append(FunList other);

    /**
     * Вставляє значення у відсортований за неспаданням список
     * так, щоб результат теж був відсортований.
     *
     * @param value значення, яке потрібно вставити
     * @return новий відсортований список, довший на один елемент;
     *         поточний список не змінюється
     */
    public abstract FunList insertInOrder(int value);

    /**
     * Повертає елементи списку, впорядковані за неспаданням.
     * Повторювані значення зберігаються.
     *
     * @return новий відсортований список з тими самими елементами;
     *         поточний список не змінюється
     */
    public abstract FunList sort();

    /**
     * Дописує елементи списку до {@code builder} через один пробіл,
     * без дужок. Використовується методом {@link #toString()}.
     *
     * @param builder буфер, до якого дописується текст; не {@code null}
     */
    protected abstract void appendTo(StringBuilder builder);

    /**
     * Повертає текстове подання списку: елементи в круглих дужках,
     * розділені одним пробілом, наприклад {@code ()}, {@code (5)},
     * {@code (1 2 3)}.
     *
     * @return текстове подання списку
     */
    @Override
    public final String toString() {
        StringBuilder builder = new StringBuilder("(");
        appendTo(builder);
        return builder.append(")").toString();
    }
}
