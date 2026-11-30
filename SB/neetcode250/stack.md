# Stack

[Back to index](README.md)

## 045. Baseball Game

**Easy** · [Problem](https://leetcode.com/problems/baseball-game/) · [Compilable Java](java/P045.java)

**Approach and explanation.** Use a stack of valid scores; each operation reads only previously recorded scores.

```java
int calPoints(String[] ops) {
  List<Integer> s = new ArrayList<>();
  for (String op : ops) {
    int n = s.size();
    switch (op) {
      case "C":
        s.remove(n - 1);
        break;
      case "D":
        s.add(2 * s.get(n - 1));
        break;
      case "+":
        s.add(s.get(n - 1) + s.get(n - 2));
        break;
      default:
        s.add(Integer.parseInt(op));
    }
  }
  return s.stream().mapToInt(Integer::intValue).sum();
}
```

**Dry run.** 5,2,C,D,+ → [5] → [5,2] → [5] → [5,10] → [5,10,15]; sum 30.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How would you support undoing arbitrary operations?

## 046. Valid Parentheses

**Easy** · [Problem](https://leetcode.com/problems/valid-parentheses/) · [Compilable Java](java/P046.java)

**Approach and explanation.** Push expected closing brackets. A closing bracket must match the most recent expectation.

```java
boolean isValid(String s) {
  Deque<Character> q = new ArrayDeque<>();
  for (char c : s.toCharArray()) {
    if (c == '(') q.push(')');
    else if (c == '[') q.push(']');
    else if (c == '{') q.push('}');
    else if (q.isEmpty() || q.pop() != c) return false;
  }
  return q.isEmpty();
}
```

**Dry run.** ([]): push ), push ]; ] matches; ) matches; empty → true.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How would quotes and escaped brackets affect a parser?

## 047. Implement Stack Using Queues

**Easy** · [Problem](https://leetcode.com/problems/implement-stack-using-queues/) · [Compilable Java](java/P047.java)

**Approach and explanation.** After enqueueing a new value, rotate all older values behind it. The queue front is therefore the stack top.

```java
class MyStack {
  Queue<Integer> q = new ArrayDeque<>();

  public void push(int x) {
    q.add(x);
    for (int i = 1, n = q.size(); i < n; i++) q.add(q.remove());
  }

  public int pop() {
    return q.remove();
  }

  public int top() {
    return q.element();
  }

  public boolean empty() {
    return q.isEmpty();
  }
}
```

**Dry run.** push 1 → [1]; push 2 → [2,1]; pop → 2.

**Time and space complexity.** Push O(n); pop/top/empty O(1); O(n) space.

**Follow-up.** Can you instead make push constant time?

## 048. Implement Queue using Stacks

**Easy** · [Problem](https://leetcode.com/problems/implement-queue-using-stacks/) · [Compilable Java](java/P048.java)

**Approach and explanation.** Push into an input stack. Transfer to the output stack only when output is empty; reversal restores FIFO order.

```java
class MyQueue {
  Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();

  void prepare() {
    if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop());
  }

  public void push(int x) {
    in.push(x);
  }

  public int pop() {
    prepare();
    return out.pop();
  }

  public int peek() {
    prepare();
    return out.element();
  }

  public boolean empty() {
    return in.isEmpty() && out.isEmpty();
  }
}
```

**Dry run.** push 1,2: input [2,1]; transfer → output [1,2]; pop → 1.

**Time and space complexity.** Amortized O(1) per operation, worst-case O(n) transfer; O(n) space.

**Follow-up.** Prove the amortized bound by counting moves per element.

## 049. Min Stack

**Medium** · [Problem](https://leetcode.com/problems/min-stack/) · [Compilable Java](java/P049.java)

**Approach and explanation.** Store each value together with the minimum of the stack ending at that value. Popping automatically restores the previous minimum.

```java
class MinStack {
  Deque<int[]> s = new ArrayDeque<>();

  public void push(int x) {
    s.push(new int[] {x, s.isEmpty() ? x : Math.min(x, s.peek()[1])});
  }

  public void pop() {
    s.pop();
  }

  public int top() {
    return s.element()[0];
  }

  public int getMin() {
    return s.element()[1];
  }
}
```

**Dry run.** push 3,1,2 → pairs (3,3),(1,1),(2,1); pop 2 → minimum remains 1.

**Time and space complexity.** O(1) per operation; O(n) space.

**Follow-up.** Can the extra minimum stack store only changes?

## 050. Evaluate Reverse Polish Notation

**Medium** · [Problem](https://leetcode.com/problems/evaluate-reverse-polish-notation/) · [Compilable Java](java/P050.java)

**Approach and explanation.** Numbers push operands; an operator pops right operand before left operand. Java integer division truncates toward zero as required.

```java
int evalRPN(String[] tokens) {
  Deque<Integer> s = new ArrayDeque<>();
  for (String t : tokens) {
    if (t.length() == 1 && "+-*/".contains(t)) {
      int b = s.pop(), a = s.pop();
      switch (t) {
        case "+":
          s.push(a + b);
          break;
        case "-":
          s.push(a - b);
          break;
        case "*":
          s.push(a * b);
          break;
        default:
          s.push(a / b);
      }
    } else s.push(Integer.parseInt(t));
  }
  return s.pop();
}
```

**Dry run.** 2,1,+,3,* → [2,1] → [3] → [3,3] → [9].

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How would you validate malformed expressions?

## 051. Asteroid Collision

**Medium** · [Problem](https://leetcode.com/problems/asteroid-collision/) · [Compilable Java](java/P051.java)

**Approach and explanation.** Only a right-moving stack top and a new left-moving asteroid can collide. Resolve that pair repeatedly until the new asteroid dies or becomes safe.

```java
int[] asteroidCollision(int[] a) {
  int[] s = new int[a.length];
  int n = 0;
  for (int x : a) {
    boolean alive = true;
    while (alive && x < 0 && n > 0 && s[n - 1] > 0) {
      if (s[n - 1] < -(long) x) n--;
      else {
        if (s[n - 1] == -(long) x) n--;
        alive = false;
      }
    }
    if (alive) s[n++] = x;
  }
  return Arrays.copyOf(s, n);
}
```

**Dry run.** [5,10,-5]: -5 meets 10 and dies → [5,10]; [8,-8] destroys both.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** Why is each asteroid popped at most once?

## 052. Daily Temperatures

**Medium** · [Problem](https://leetcode.com/problems/daily-temperatures/) · [Compilable Java](java/P052.java)

**Approach and explanation.** Keep unresolved days in decreasing temperature order. A warmer day resolves every smaller temperature at the top.

```java
int[] dailyTemperatures(int[] t) {
  int[] out = new int[t.length];
  Deque<Integer> s = new ArrayDeque<>();
  for (int i = 0; i < t.length; i++) {
    while (!s.isEmpty() && t[s.peek()] < t[i]) {
      int j = s.pop();
      out[j] = i - j;
    }
    s.push(i);
  }
  return out;
}
```

**Dry run.** [73,74,75,71]: day 1 resolves day 0 with wait 1; day 2 resolves day 1; remaining days get 0.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How would circular temperatures change the scan?

## 053. Online Stock Span

**Medium** · [Problem](https://leetcode.com/problems/online-stock-span/) · [Compilable Java](java/P053.java)

**Approach and explanation.** Compress consecutive dominated prices into a pair of price and span. Popping a pair adds its entire span.

```java
class StockSpanner {
  Deque<int[]> s = new ArrayDeque<>();

  public int next(int price) {
    int span = 1;
    while (!s.isEmpty() && s.peek()[0] <= price) span += s.pop()[1];
    s.push(new int[] {price, span});
    return span;
  }
}
```

**Dry run.** 100,80,60,70: spans 1,1,1,2 because 70 absorbs 60.

**Time and space complexity.** Amortized O(1) per next; O(n) space.

**Follow-up.** Why can one call still take linear time?

## 054. Car Fleet

**Medium** · [Problem](https://leetcode.com/problems/car-fleet/) · [Compilable Java](java/P054.java)

**Approach and explanation.** Sort cars from nearest target to farthest. A following car joins the preceding fleet when its independent arrival time is no greater than that fleet’s time.

```java
int carFleet(int target, int[] position, int[] speed) {
  Integer[] order = new Integer[position.length];
  for (int i = 0; i < order.length; i++) order[i] = i;
  Arrays.sort(order, (a, b) -> Integer.compare(position[b], position[a]));
  int fleets = 0;
  double last = -1;
  for (int i : order) {
    double time = (target - (double) position[i]) / speed[i];
    if (time > last) {
      last = time;
      fleets++;
    }
  }
  return fleets;
}
```

**Dry run.** target 12: (10,2) time1; (8,4) time1 joins; (0,1) time12 creates second fleet.

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** What happens if cars are already given in position order?

## 055. Simplify Path

**Medium** · [Problem](https://leetcode.com/problems/simplify-path/) · [Compilable Java](java/P055.java)

**Approach and explanation.** Process path components: ignore empty components and dots, pop on dot-dot, and append ordinary names. Dot-dot at root stays at root.

```java
String simplifyPath(String path) {
  Deque<String> q = new ArrayDeque<>();
  for (String part : path.split("/")) {
    if (part.equals("..")) {
      if (!q.isEmpty()) q.removeLast();
    } else if (!part.isEmpty() && !part.equals(".")) q.addLast(part);
  }
  return "/" + String.join("/", q);
}
```

**Dry run.** /a/./b/../c// → a,b then pop b then c → /a/c.

**Time and space complexity.** O(n) time and space.

**Follow-up.** Why does resolving symbolic links require filesystem knowledge?

## 056. Decode String

**Medium** · [Problem](https://leetcode.com/problems/decode-string/) · [Compilable Java](java/P056.java)

**Approach and explanation.** On an opening bracket save the current prefix and repetition count, then build the inner string. On closing, append the repeated inner result to its saved prefix.

```java
String decodeString(String s) {
  Deque<Integer> counts = new ArrayDeque<>();
  Deque<StringBuilder> prefixes = new ArrayDeque<>();
  StringBuilder cur = new StringBuilder();
  int k = 0;
  for (char c : s.toCharArray()) {
    if (Character.isDigit(c)) k = k * 10 + c - '0';
    else if (c == '[') {
      counts.push(k);
      prefixes.push(cur);
      k = 0;
      cur = new StringBuilder();
    } else if (c == ']') {
      String part = cur.toString();
      cur = prefixes.pop();
      int times = counts.pop();
      while (times-- > 0) cur.append(part);
    } else cur.append(c);
  }
  return cur.toString();
}
```

**Dry run.** 2[a3[b]]: inner 3[b] → bbb; a+bbb → abbb; repeat twice → abbbabbb.

**Time and space complexity.** O(nD) time in the worst case, D maximum nesting depth and n decoded size plus input size; O(n+input length) space.

**Follow-up.** How would you reject a decoded result that exceeds a size limit?

## 057. Maximum Frequency Stack

**Hard** · [Problem](https://leetcode.com/problems/maximum-frequency-stack/) · [Compilable Java](java/P057.java)

**Approach and explanation.** Group pushes by the frequency they attain. The highest-frequency group is a stack, naturally breaking ties by recency.

```java
class FreqStack {
  Map<Integer, Integer> freq = new HashMap<>();
  Map<Integer, Deque<Integer>> groups = new HashMap<>();
  int max;

  public void push(int x) {
    int f = freq.merge(x, 1, Integer::sum);
    max = Math.max(max, f);
    groups.computeIfAbsent(f, k -> new ArrayDeque<>()).push(x);
  }

  public int pop() {
    Deque<Integer> q = groups.get(max);
    int x = q.pop();
    freq.put(x, freq.get(x) - 1);
    if (q.isEmpty()) max--;
    return x;
  }
}
```

**Dry run.** push 5,7,5,7,4,5: max frequency 3 → pop 5; frequency 2 group then pops 7.

**Time and space complexity.** Expected O(1) per operation; O(n) space.

**Follow-up.** How would deleting an arbitrary element complicate recency?

## 058. Largest Rectangle In Histogram

**Hard** · [Problem](https://leetcode.com/problems/largest-rectangle-in-histogram/) · [Compilable Java](java/P058.java)

**Approach and explanation.** Maintain increasing bar indices. When a shorter bar appears, each popped height has found its right boundary; the new stack top defines its left boundary. A final zero flushes remaining bars.

```java
int largestRectangleArea(int[] h) {
  Deque<Integer> s = new ArrayDeque<>();
  int best = 0;
  for (int i = 0; i <= h.length; i++) {
    int cur = i == h.length ? 0 : h[i];
    while (!s.isEmpty() && h[s.peek()] > cur) {
      int height = h[s.pop()], left = s.isEmpty() ? -1 : s.peek();
      best = Math.max(best, height * (i - left - 1));
    }
    s.push(i);
  }
  return best;
}
```

**Dry run.** [2,1,2]: at 1 pop 2 giving area 2; final zero pops right 2, then height 1 over width 3 → answer 3.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How does this solve maximal rectangles in a binary matrix?
