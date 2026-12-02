package ua.edu.sumdu.reengineering.lab3;

import java.util.Objects;

/**
 * Непорожній список: голова (перший елемент) і хвіст (решта списку).
 * Поля незмінні, тому вузол після створення не змінюється.
 *
 * @author Косілов Владислав
 * @since 2026
 */
public final class Cons extends FunList {

    private final int head;
    private final FunList tail;

    /**
     * Створює список з голови і хвоста.
     *
     * @param head перший елемент
     * @param tail решта списку; не {@code null}, для кінця списку —
     *             {@link Empty#instance()}
     * @throws NullPointerException якщо {@code tail == null}
     */
    public Cons(int head, FunList tail) {
        this.head = head;
        this.tail = Objects.requireNonNull(tail, "tail must not be null");
    }

    /**
     * Створює список з одного елемента.
     *
     * @param head єдиний елемент; хвостом стає {@link Empty#instance()}
     */
    public Cons(int head) {
        this(head, Empty.instance());
    }

    /**
     * {@inheritDoc}
     *
     * @return завжди {@code false}
     */
    @Override
    public boolean isEmpty() {
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int head() {
        return head;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public FunList tail() {
        return tail;
    }

    /**
     * {@inheritDoc}
     *
     * @param other {@inheritDoc}
     * @return {@inheritDoc}
     * @throws NullPointerException {@inheritDoc}
     */
    @Override
    public FunList append(FunList other) {
        Objects.requireNonNull(other, "other must not be null");
        return new Cons(head, tail.append(other));
    }

    /**
     * {@inheritDoc}
     *
     * @param value {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Override
    public FunList insertInOrder(int value) {
        if (value <= head) {
            return new Cons(value, this);
        }
        return new Cons(head, tail.insertInOrder(value));
    }

    /**
     * {@inheritDoc}
     *
     * <p>Сортування вставками: спочатку сортується хвіст, потім голова
     * вставляється в нього методом {@link #insertInOrder(int)}.
     *
     * @return {@inheritDoc}
     */
    @Override
    public FunList sort() {
        return tail.sort().insertInOrder(head);
    }

    @Override
    protected void appendTo(StringBuilder builder) {
        builder.append(head);
        if (!tail.isEmpty()) {
            builder.append(' ');
            tail.appendTo(builder);
        }
    }
}
