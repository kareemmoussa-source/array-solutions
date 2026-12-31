# Array-backed stacks in Java

A data structures exercise comparing iterative and recursive search, dynamic array growth and merge sort. Both stacks use last-in, first-out order. A search returns the distance from the top to the nearest matching value, or `-1` if absent.

## Run with a JDK

```sh
javac *.java
java StackTest
java STester
java ESTester
```

[StackTest](StackTest.java) checks empty operations, null insertion, resizing to 1,024 elements, LIFO order, duplicate search and preservation of stack order after sorting. The two demo programs print examples using city names.

## How it works

| Operation | Implementation | Time |
| --- | --- | --- |
| Push | [S](S.java) doubles the backing array when full | O(1) amortized |
| Pop or top | Read the last occupied slot | O(1) |
| Search | [S](S.java) scans from the top. [ES](ES.java) pops recursively and restores items | O(n) |
| Snapshot | ES uses a temporary stack to return items top first | O(n) |
| Sorted snapshot | ES merge-sorts a copy in natural order | O(n log n) |

For example, passing `[3, 1, 3, 2]` to the extended stack places 2 on top. Searching for 3 returns 1. The sorted snapshot is `[1, 2, 3, 3]` and the next pop still returns 2.

Recursive search uses O(n) call-stack space. Prefer the iterative version for deep stacks. Both reject null insertions and throw [EmptyStackException](EmptyStackException.java) when reading an empty stack.

## What the tests protect

- **Stable sorting.** For equal keys, the item closest to the top appears first in the sorted copy. Editing that copy leaves the stack intact.
- **Failed searches.** Recursive search restores each popped item in a `finally` block, even when an element's equality check throws.
- **Reference checks.** With seed 42, the suite generates stacks of sizes 0–127, compares 2,944 search results with `List.indexOf`, and checks every sorted snapshot against `Arrays.sort`.
