package ua.edu.sumdu.reengineering.lab3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FunListTest {

    @Test
    void emptyShouldBeSingleton() {
        assertSame(Empty.instance(), Empty.instance());
    }

    @Test
    void oneArgumentConstructorShouldUseEmptyTail() {
        FunList list = new Cons(5);
        assertEquals(5, list.head());
        assertSame(Empty.instance(), list.tail());
    }

    @Test
    void appendShouldPreserveSources() {
        FunList left = new Cons(1, new Cons(2));
        FunList right = new Cons(3);

        FunList result = left.append(right);

        assertEquals("(1 2 3)", result.toString());
        assertEquals("(1 2)", left.toString());
        assertEquals("(3)", right.toString());
    }

    @Test
    void appendShouldRejectNull() {
        FunList list = new Cons(1);

        assertThrows(NullPointerException.class,
                () -> list.append(null));
    }

    @Test
    void emptyHeadShouldThrow() {
        assertThrows(java.util.NoSuchElementException.class,
                () -> Empty.instance().head());
    }

    @Test
    void toStringShouldUseExactFormat() {
        assertEquals("()", Empty.instance().toString());
        assertEquals("(5)", new Cons(5).toString());
        assertEquals("(-2 0 7 7)",
                new Cons(-2, new Cons(0, new Cons(7, new Cons(7)))).toString());
    }

    @Test
    void appendWithEmpty() {
        FunList list = new Cons(1, new Cons(2));

        assertSame(list, Empty.instance().append(list));
        assertEquals("(1 2)", list.append(Empty.instance()).toString());
        assertSame(Empty.instance(), Empty.instance().append(Empty.instance()));
    }

    @Test
    void insertInOrderAtBeginning() {
        FunList sorted = new Cons(3, new Cons(5, new Cons(7)));

        FunList res1 = sorted.insertInOrder(1);
        assertEquals("(1 3 5 7)", res1.toString());

        FunList res2 = sorted.insertInOrder(3);
        assertEquals("(3 3 5 7)", res2.toString());

        FunList resEmpty = Empty.instance().insertInOrder(42);
        assertEquals("(42)", resEmpty.toString());
    }

    @Test
    void insertInOrderInMiddleOrEnd() {
        FunList sorted = new Cons(1, new Cons(4, new Cons(7)));

        FunList middle = sorted.insertInOrder(5);
        assertEquals("(1 4 5 7)", middle.toString());

        FunList end = sorted.insertInOrder(10);
        assertEquals("(1 4 7 10)", end.toString());
    }

    @Test
    void sortWithDuplicates() {
        FunList unsorted = new Cons(4, new Cons(1, new Cons(4, new Cons(2, new Cons(1)))));
        FunList sorted = unsorted.sort();
        assertEquals("(1 1 2 4 4)", sorted.toString());
        assertEquals("(4 1 4 2 1)", unsorted.toString());
    }
}
