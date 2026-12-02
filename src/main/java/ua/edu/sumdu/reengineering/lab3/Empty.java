package ua.edu.sumdu.reengineering.lab3;

import java.util.NoSuchElementException;

public final class Empty extends FunList {

    // TODO: реалізувати Singleton
    // TODO: додати Javadoc до public API

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public int head() {
        throw new NoSuchElementException("head() requires a non-empty list");
    }

    @Override
    public FunList tail() {
        throw new NoSuchElementException("tail() requires a non-empty list");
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
        // порожній список нічого не додає
    }
}
