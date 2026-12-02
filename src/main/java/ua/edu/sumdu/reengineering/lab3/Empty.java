package ua.edu.sumdu.reengineering.lab3;

import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Порожній список. Реалізований як Singleton: єдиний екземпляр
 * повертає {@link #instance()}, відкритого конструктора немає.
 *
 * @author Косілов Владислав
 * @since 2026
 */
public final class Empty extends FunList {

    private static final Empty INSTANCE = new Empty();

    private Empty() {
    }

    /**
     * Повертає єдиний екземпляр порожнього списку.
     *
     * @return порожній список; при кожному виклику той самий об'єкт
     */
    public static Empty instance() {
        return INSTANCE;
    }

    /**
     * {@inheritDoc}
     *
     * @return завжди {@code true}
     */
    @Override
    public boolean isEmpty() {
        return true;
    }

    /**
     * Порожній список не має голови.
     *
     * @return не повертає значення
     * @throws NoSuchElementException завжди
     */
    @Override
    public int head() {
        throw new NoSuchElementException("head() requires a non-empty list");
    }

    /**
     * Порожній список не має хвоста.
     *
     * @return не повертає значення
     * @throws NoSuchElementException завжди
     */
    @Override
    public FunList tail() {
        throw new NoSuchElementException("tail() requires a non-empty list");
    }

    /**
     * {@inheritDoc}
     *
     * @param other {@inheritDoc}
     * @return сам список {@code other}
     * @throws NullPointerException {@inheritDoc}
     */
    @Override
    public FunList append(FunList other) {
        return Objects.requireNonNull(other, "other must not be null");
    }

    /**
     * {@inheritDoc}
     *
     * @param value {@inheritDoc}
     * @return список з одного елемента {@code value}
     */
    @Override
    public FunList insertInOrder(int value) {
        return new Cons(value, this);
    }

    /**
     * {@inheritDoc}
     *
     * @return цей самий порожній список
     */
    @Override
    public FunList sort() {
        return this;
    }

    @Override
    protected void appendTo(StringBuilder builder) {
    }
}
