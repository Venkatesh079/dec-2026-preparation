# Heap / Priority Queue

[Back to index](README.md)

## 110. Kth Largest Element In a Stream

**Easy** · [Problem](https://leetcode.com/problems/kth-largest-element-in-a-stream/) · [Compilable Java](java/P110.java)

**Approach and explanation.** Retain only the k largest values in a min heap; its root is the kth largest.

```java
class KthLargest {
  final int k;
  PriorityQueue<Integer> q = new PriorityQueue<>();

  public KthLargest(int k, int[] nums) {
    this.k = k;
    for (int x : nums) add(x);
  }

  public int add(int val) {
    q.add(val);
    if (q.size() > k) q.remove();
    return q.element();
  }
}
```

**Dry run.** k3,[4,5,8,2] retains4,5,8; add3 discards3 →4.

**Time and space complexity.** O(log k) add; O(k) space; construction O(n log k).

**Follow-up.** How would you support a changing k?

## 111. Last Stone Weight

**Easy** · [Problem](https://leetcode.com/problems/last-stone-weight/) · [Compilable Java](java/P111.java)

**Approach and explanation.** A max heap retrieves the two heaviest stones; reinsert their positive difference.

```java
int lastStoneWeight(int[] a) {
  PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.reverseOrder());
  for (int x : a) q.add(x);
  while (q.size() > 1) {
    int x = q.remove(), y = q.remove();
    if (x != y) q.add(x - y);
  }
  return q.isEmpty() ? 0 : q.remove();
}
```

**Dry run.** [2,7,4,1,8,1]:8−7=1,4−2=2,2−1=1,1−1=0 →1.

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** Can a bounded weight range support counting buckets?

## 112. K Closest Points to Origin

**Medium** · [Problem](https://leetcode.com/problems/k-closest-points-to-origin/) · [Compilable Java](java/P112.java)

**Approach and explanation.** Sort by squared Euclidean distance; square roots preserve order and are unnecessary. Use long arithmetic for distances. Mutates the outer array order.

```java
int[][] kClosest(int[][] points, int k) {
  Arrays.sort(points, Comparator.comparingLong(p -> (long) p[0] * p[0] + (long) p[1] * p[1]));
  return Arrays.copyOf(points, k);
}
```

**Dry run.** [[1,3],[-2,2]],k1: distances10 and8 →[-2,2].

**Time and space complexity.** O(n log n) time; O(n) sorting workspace plus O(k) output references.

**Follow-up.** How would quickselect improve expected time?

## 113. Kth Largest Element In An Array

**Medium** · [Problem](https://leetcode.com/problems/kth-largest-element-in-an-array/) · [Compilable Java](java/P113.java)

**Approach and explanation.** Retain the k largest elements in a min heap, discarding the smallest on overflow.

```java
int findKthLargest(int[] a, int k) {
  PriorityQueue<Integer> q = new PriorityQueue<>();
  for (int x : a) {
    q.add(x);
    if (q.size() > k) q.remove();
  }
  return q.element();
}
```

**Dry run.** [3,2,1,5,6,4], k=2: retained values {3}, {2,3}, {2,3}, {3,5}, {5,6}, {5,6}; heap minimum 5 is the second largest.

**Time and space complexity.** O(n log k) time; O(k) space.

**Follow-up.** What is quickselect’s worst-case complexity?

## 114. Task Scheduler

**Medium** · [Problem](https://leetcode.com/problems/task-scheduler/) · [Compilable Java](java/P114.java)

**Approach and explanation.** The most frequent task creates f−1 cooldown blocks. The last block contains every task tied for highest frequency; remaining tasks either fill gaps or force the total task count to dominate.

```java
int leastInterval(char[] tasks, int n) {
  int[] f = new int[26];
  for (char c : tasks) f[c - 'A']++;
  int max = 0, ties = 0;
  for (int x : f) {
    if (x > max) {
      max = x;
      ties = 1;
    } else if (x == max) ties++;
  }
  return Math.max(tasks.length, (max - 1) * (n + 1) + ties);
}
```

**Dry run.** AAABBB,n2: f3,ties2 → max(6,(3−1)×3+2)=8.

**Time and space complexity.** O(n+26) time; O(1) space.

**Follow-up.** How would you construct an actual valid schedule?

## 115. Design Twitter

**Medium** · [Problem](https://leetcode.com/problems/design-twitter/) · [Compilable Java](java/P115.java)

**Approach and explanation.** Record timestamped tweets and follow sets. A feed query gathers the user’s and followees’ tweets into a newest-first heap and extracts up to ten. This simple version favors clarity over query efficiency.

```java
class Twitter {
  long clock;
  Map<Integer, List<long[]>> tweets = new HashMap<>();
  Map<Integer, Set<Integer>> follows = new HashMap<>();

  public void postTweet(int userId, int tweetId) {
    tweets.computeIfAbsent(userId, k -> new ArrayList<>()).add(new long[] {clock++, tweetId});
  }

  public List<Integer> getNewsFeed(int userId) {
    Set<Integer> users = new HashSet<>(follows.getOrDefault(userId, Collections.emptySet()));
    users.add(userId);
    PriorityQueue<long[]> q = new PriorityQueue<>((a, b) -> Long.compare(b[0], a[0]));
    for (int u : users) q.addAll(tweets.getOrDefault(u, Collections.emptyList()));
    List<Integer> out = new ArrayList<>();
    while (out.size() < 10 && !q.isEmpty()) out.add((int) q.remove()[1]);
    return out;
  }

  public void follow(int followerId, int followeeId) {
    follows.computeIfAbsent(followerId, k -> new HashSet<>()).add(followeeId);
  }

  public void unfollow(int followerId, int followeeId) {
    Set<Integer> s = follows.get(followerId);
    if (s != null) s.remove(followeeId);
  }
}
```

**Dry run.** user1 posts5, follows2; user2 posts6 later → feed[6,5]; unfollow2 →[5].

**Time and space complexity.** Post/follow/unfollow expected O(1); feed O(T log T) time and O(T) space for visible T tweets; total storage O(all tweets+follows).

**Follow-up.** How can a k-way heap merge inspect only the newest tweets?

## 116. Single Threaded CPU

**Medium** · [Problem](https://leetcode.com/problems/single-threaded-cpu/) · [Compilable Java](java/P116.java)

**Approach and explanation.** Sort by enqueue time and place available tasks into a heap ordered by duration then original index. Jump time to the next arrival when idle.

```java
int[] getOrder(int[][] tasks) {
  int n = tasks.length;
  int[][] a = new int[n][3];
  for (int i = 0; i < n; i++) a[i] = new int[] {tasks[i][0], tasks[i][1], i};
  Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
  PriorityQueue<int[]> q =
      new PriorityQueue<>(
          (x, y) -> x[1] != y[1] ? Integer.compare(x[1], y[1]) : Integer.compare(x[2], y[2]));
  int i = 0, w = 0;
  long time = 0;
  int[] out = new int[n];
  while (w < n) {
    if (q.isEmpty()) time = Math.max(time, a[i][0]);
    while (i < n && a[i][0] <= time) q.add(a[i++]);
    int[] x = q.remove();
    time += x[1];
    out[w++] = x[2];
  }
  return out;
}
```

**Dry run.** [[1,2],[2,4],[3,2],[4,1]]: run0 at1..3, then2 at3..5, then3, then1 →[0,2,3,1].

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** Why must simulated time use long?

## 117. Reorganize String

**Medium** · [Problem](https://leetcode.com/problems/reorganize-string/) · [Compilable Java](java/P117.java)

**Approach and explanation.** Repeatedly take the most frequent available letter, holding the previously used letter out of the heap until a different letter is selected.

```java
String reorganizeString(String s) {
  int[] f = new int[26];
  for (char c : s.toCharArray()) f[c - 'a']++;
  PriorityQueue<int[]> q = new PriorityQueue<>((a, b) -> Integer.compare(b[1], a[1]));
  for (int i = 0; i < 26; i++) if (f[i] > 0) q.add(new int[] {i, f[i]});
  StringBuilder b = new StringBuilder();
  int[] prev = null;
  while (!q.isEmpty()) {
    int[] x = q.remove();
    b.append((char) ('a' + x[0]));
    x[1]--;
    if (prev != null && prev[1] > 0) q.add(prev);
    prev = x;
  }
  return b.length() == s.length() ? b.toString() : "";
}
```

**Dry run.** aab: take a,hold a; take b,reinsert a; take a →aba.

**Time and space complexity.** O(n log A) time; O(A) auxiliary space plus output, A alphabet size.

**Follow-up.** What frequency bound characterizes impossibility?

## 118. Longest Happy String

**Medium** · [Problem](https://leetcode.com/problems/longest-happy-string/) · [Compilable Java](java/P118.java)

**Approach and explanation.** Choose the most frequent remaining letter unless it would create three equal consecutive letters; then choose the next most frequent. Stop if none is legal.

```java
String longestDiverseString(int a, int b, int c) {
  PriorityQueue<int[]> q = new PriorityQueue<>((x, y) -> Integer.compare(y[1], x[1]));
  int[] counts = {a, b, c};
  for (int i = 0; i < 3; i++) if (counts[i] > 0) q.add(new int[] {i, counts[i]});
  StringBuilder out = new StringBuilder();
  while (!q.isEmpty()) {
    int[] x = q.remove();
    int n = out.length();
    if (n >= 2 && out.charAt(n - 1) == 'a' + x[0] && out.charAt(n - 2) == 'a' + x[0]) {
      if (q.isEmpty()) break;
      int[] y = q.remove();
      out.append((char) ('a' + y[0]));
      if (--y[1] > 0) q.add(y);
      q.add(x);
    } else {
      out.append((char) ('a' + x[0]));
      if (--x[1] > 0) q.add(x);
    }
  }
  return out.toString();
}
```

**Dry run.** a1,b1,c4: choose c,c; third c forbidden, choose a; then c,c,b gives length6.

**Time and space complexity.** O(a+b+c) time; O(1) auxiliary space plus output.

**Follow-up.** How would the rule generalize to maximum runs of length r?

## 119. Car Pooling

**Medium** · [Problem](https://leetcode.com/problems/car-pooling/) · [Compilable Java](java/P119.java)

**Approach and explanation.** Combine passenger deltas at each location in sorted order. Applying the combined delta naturally handles drop-offs before pickups at the same location.

```java
boolean carPooling(int[][] trips, int capacity) {
  TreeMap<Integer, Integer> changes = new TreeMap<>();
  for (int[] t : trips) {
    changes.merge(t[1], t[0], Integer::sum);
    changes.merge(t[2], -t[0], Integer::sum);
  }
  int load = 0;
  for (int d : changes.values()) {
    load += d;
    if (load > capacity) return false;
  }
  return true;
}
```

**Dry run.** [2,1,5],[3,5,7],capacity3: deltas at1:+2,5:+1,7:−3 → loads2,3,0 →true.

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** How can bounded locations permit a difference array?

## 120. Find Median From Data Stream

**Hard** · [Problem](https://leetcode.com/problems/find-median-from-data-stream/) · [Compilable Java](java/P120.java)

**Approach and explanation.** A max heap holds the lower half and a min heap the upper half. Keep lower equal in size or one larger; their roots determine the median.

```java
class MedianFinder {
  PriorityQueue<Integer> low = new PriorityQueue<>(Comparator.reverseOrder()),
      high = new PriorityQueue<>();

  public void addNum(int num) {
    low.add(num);
    high.add(low.remove());
    if (high.size() > low.size()) low.add(high.remove());
  }

  public double findMedian() {
    return low.size() > high.size()
        ? low.element()
        : ((long) low.element() + high.element()) / 2.0;
  }
}
```

**Dry run.** add1 →lower1; add2 →lower1,upper2 →1.5; add3 →lower2,upper3 →2.

**Time and space complexity.** O(log n) insertion; O(1) median; O(n) space.

**Follow-up.** How would deletions support a sliding-window median?

## 121. IPO

**Hard** · [Problem](https://leetcode.com/problems/ipo/) · [Compilable Java](java/P121.java)

**Approach and explanation.** Sort projects by required capital. At each round, move affordable projects into a maximum-profit heap and choose the best. Profits are nonnegative under the problem constraints.

```java
int findMaximizedCapital(int k, int w, int[] profits, int[] capital) {
  int[][] p = new int[profits.length][2];
  for (int i = 0; i < p.length; i++) p[i] = new int[] {capital[i], profits[i]};
  Arrays.sort(p, Comparator.comparingInt(x -> x[0]));
  PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.reverseOrder());
  int i = 0;
  while (k-- > 0) {
    while (i < p.length && p[i][0] <= w) q.add(p[i++][1]);
    if (q.isEmpty()) break;
    w += q.remove();
  }
  return w;
}
```

**Dry run.** k2,w0,profits[1,2,3],capital[0,1,1]: choose profit1 →w1; choose3 →w4.

**Time and space complexity.** O(n log n+k log n) time; O(n) space.

**Follow-up.** Why would negative profits require an explicit stop condition?
