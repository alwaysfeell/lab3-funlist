package ua.edu.sumdu.reengineering.lab3;

import java.util.Objects;

public final class Cons extends FunList {

    private final int head;
    private final FunList tail;

    public Cons(int head, FunList tail) {
        this.head = head;
        this.tail = Objects.requireNonNull(tail);
    }

    public Cons(int head) {
        // TODO: після реалізації Singleton замінити на:
        // this(head, Empty.instance());
        throw new UnsupportedOperationException(
                "TODO: initialize tail with Empty.instance()");
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public int head() {
        return head;
    }

    @Override
    public FunList tail() {
        return tail;
    }

    @Override
    public FunList append(FunList other) {
        // TODO
        throw new UnsupportedOperationException();
    }

    @Override
    public FunList insertInOrder(int value) {
        // TODO
        throw new UnsupportedOperationException();
    }

    @Override
    public FunList sort() {
        // TODO
        throw new UnsupportedOperationException();
    }

    @Override
    protected void appendTo(StringBuilder builder) {
        // TODO: сформувати текст без модифікації списку
    }
}
