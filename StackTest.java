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

    private static final class Item implements Comparable<Item> {
        final int key;
        Item(int key) { this.key = key; }
        public int compareTo(Item other) { return Integer.compare(key, other.key); }
        public int hashCode() { return key; }
        public boolean equals(Object other) {
            if (key == 0 && other instanceof Item && ((Item) other).key == -1)
                throw new IllegalArgumentException("Comparison failed");
            return this == other;
        }
    }

    private static void checkSnapshots() {
        Item first = new Item(1), last = new Item(1), low = new Item(0);
        ES<Item> items = new ES<>(new Item[]{first, low, last});
        Comparable<?>[] sorted = items.toSortedArray();
        check(sorted[0] == low && sorted[1] == last && sorted[2] == first, "stable ties");
        rejects(IllegalArgumentException.class, () -> items.search(new Item(-1)));
        check(Arrays.equals(items.toArray(), new Item[]{last, low, first}), "failed search restoration");
        sorted[0] = null;
        check(items.top() == last && items.size() == 3, "independent snapshot");

        java.util.Random random = new java.util.Random(42);
        for (int n = 0; n < 128; n++) {
            Integer[] input = new Integer[n];
            for (int i = 0; i < n; i++) input[i] = random.nextInt(21) - 10;
            ES<Integer> stack = new ES<>(input);
            java.util.List<Integer> expected = new java.util.ArrayList<>(Arrays.asList(input));
            java.util.Collections.reverse(expected);
            for (int key = -11; key <= 11; key++)
                check(stack.search(key) == expected.indexOf(key), "search size " + n);
            Arrays.sort(input);
            check(Arrays.equals(stack.toSortedArray(), input), "sort size " + n);
            check(Arrays.equals(stack.toArray(), expected.toArray()), "order size " + n);
        }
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
        checkSnapshots();
        System.out.println("Stack checks passed, including 128 deterministic snapshot cases.");
    }
}
