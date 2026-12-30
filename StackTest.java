import java.util.Arrays;

public class StackTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void rejects(Class<? extends RuntimeException> type, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException error) {
            if (type.isInstance(error)) return;
            throw error;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }

    public static void main(String[] args) {
        S<Integer> stack = new S<>();
        rejects(EmptyStackException.class, stack::pop);
        rejects(EmptyStackException.class, stack::top);
        rejects(IllegalArgumentException.class, () -> stack.push(null));
        for (int i = 0; i < 1024; i++) stack.push(i);
        check(stack.size() == 1024 && stack.search(0) == 1023, "resize");
        for (int i = 1023; i >= 0; i--) check(stack.pop() == i, "LIFO");
        stack.push(2);
        stack.makeEmpty();
        check(stack.isEmpty(), "clear");

        ES<Integer> extended = new ES<>(new Integer[]{3, 1, 3, 2});
        check(extended.search(3) == 1 && extended.search(9) == -1, "search");
        check(Arrays.equals(extended.toSortedArray(), new Integer[]{1, 2, 3, 3}), "sort");
        check(Arrays.equals(extended.toArray(), new Integer[]{2, 3, 1, 3}), "restoration");
        check(extended.size() == 4 && extended.pop() == 2, "top preserved");
        System.out.println("Stack checks passed.");
    }
}
