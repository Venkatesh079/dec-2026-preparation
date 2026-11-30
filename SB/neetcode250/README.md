# NeetCode 250 — Java study guide

250 original Java solutions organized by topic. Each entry includes an approach, a concrete dry run, time and space complexity, and an interview follow-up.

Catalog checked November 30, 2026 against the [official NeetCode 250 list](https://neetcode.io/practice/practice/neetcode250). Problem titles and grouping come from that catalog; explanations, examples, and implementations are written for this guide. These are independent educational solutions, not official NeetCode editorials.

## Using the guide

1. Read the linked problem statement and try the problem before opening the solution.
2. Explain the invariant aloud, trace the example, then implement the approach yourself.
3. Discuss the follow-up and test boundary cases: empty inputs where permitted, single elements, duplicates, zeros, and numeric limits.

Java uses `java.util.*` and Java 17-compatible syntax. Each source file is isolated in a numbered wrapper such as `P001`; this lets all 250 examples compile together. For a judge submission, move the solution methods into its `Solution` class, or move the named design class out of the wrapper. Use the judge’s supplied node/interface definitions. `guess` is a local stub with configurable `hiddenNumber`; `MountainArray` is an interface. The broad local `Node` stub combines shapes needed by separate problems; use only the relevant judge type when submitting.

Unless stated otherwise, inputs satisfy the linked problem’s constraints. `n` denotes input length, `R/C` matrix dimensions, `h` tree height, and `V/E` graph vertices/edges. Hash-table bounds are expected bounds. Auxiliary space excludes returned output unless explicitly included. Recursion space is counted. Sorting may mutate inputs; pointer-relinking methods reuse list nodes.

## Topic index

| Topic | Problems | Guide |
| --- | ---: | --- |
| Arrays & Hashing | 22 | [001–022](arrays-hashing.md) |
| Two Pointers | 13 | [023–035](two-pointers.md) |
| Sliding Window | 9 | [036–044](sliding-window.md) |
| Stack | 14 | [045–058](stack.md) |
| Binary Search | 14 | [059–072](binary-search.md) |
| Linked List | 14 | [073–086](linked-list.md) |
| Trees | 23 | [087–109](trees.md) |
| Heap / Priority Queue | 12 | [110–121](heap-priority-queue.md) |
| Backtracking | 17 | [122–138](backtracking.md) |
| Tries | 4 | [139–142](tries.md) |
| Graphs | 21 | [143–163](graphs.md) |
| Advanced Graphs | 10 | [164–173](advanced-graphs.md) |
| 1-D Dynamic Programming | 17 | [174–190](1-d-dynamic-programming.md) |
| 2-D Dynamic Programming | 16 | [191–206](2-d-dynamic-programming.md) |
| Greedy | 14 | [207–220](greedy.md) |
| Intervals | 7 | [221–227](intervals.md) |
| Math & Geometry | 13 | [228–240](math-geometry.md) |
| Bit Manipulation | 10 | [241–250](bit-manipulation.md) |

## Verify locally

From this directory run:

```sh
python3 build.py
mkdir -p build
javac -d build java/*.java SmokeTests.java
java -cp build SmokeTests
```

Compilation checks all 250 source files. `SmokeTests.java` exercises representative examples and tricky cases; it is not an exhaustive correctness proof or a record of online-judge acceptance. The Markdown guide and Java files are generated from `build.py`; edit `solutions.json` and rebuild to keep them consistent.
