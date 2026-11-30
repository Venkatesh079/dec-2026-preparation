# Advanced Graphs

[Back to index](README.md)

## 164. Path with Minimum Effort

**Medium** · [Problem](https://leetcode.com/problems/path-with-minimum-effort/) · [Compilable Java](java/P164.java)

**Approach and explanation.** Use Dijkstra with path cost equal to the maximum edge difference seen so far. Relax with max(currentEffort,edgeDifference).

```java
int minimumEffortPath(int[][] a) {
  int r = a.length, c = a[0].length;
  int[][] dist = new int[r][c];
  for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
  dist[0][0] = 0;
  PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));
  q.add(new int[] {0, 0, 0});
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  while (!q.isEmpty()) {
    int[] p = q.remove();
    int cost = p[0], x = p[1], y = p[2];
    if (cost != dist[x][y]) continue;
    if (x == r - 1 && y == c - 1) return cost;
    for (int[] d : dirs) {
      int i = x + d[0], j = y + d[1];
      if (i < 0 || j < 0 || i == r || j == c) continue;
      int next = Math.max(cost, Math.abs(a[x][y] - a[i][j]));
      if (next < dist[i][j]) {
        dist[i][j] = next;
        q.add(new int[] {next, i, j});
      }
    }
  }
  return -1;
}
```

**Dry run.** [[1,2],[3,4]]: path1→2→4 has max difference2; path1→3→4 also2 →2.

**Time and space complexity.** O(RC log(RC)) time; O(RC) space.

**Follow-up.** How can binary search plus reachability solve the same problem?

## 165. Network Delay Time

**Medium** · [Problem](https://leetcode.com/problems/network-delay-time/) · [Compilable Java](java/P165.java)

**Approach and explanation.** Dijkstra finalizes shortest arrival times in a nonnegative weighted graph. The answer is the largest shortest distance, unless some vertex is unreachable.

```java
int networkDelayTime(int[][] times, int n, int k) {
  List<List<int[]>> g = new ArrayList<>();
  for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
  for (int[] e : times) g.get(e[0]).add(new int[] {e[1], e[2]});
  int[] dist = new int[n + 1];
  Arrays.fill(dist, Integer.MAX_VALUE);
  dist[k] = 0;
  PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[1]));
  q.add(new int[] {k, 0});
  while (!q.isEmpty()) {
    int[] p = q.remove();
    if (p[1] != dist[p[0]]) continue;
    for (int[] e : g.get(p[0]))
      if (p[1] + e[1] < dist[e[0]]) {
        dist[e[0]] = p[1] + e[1];
        q.add(new int[] {e[0], dist[e[0]]});
      }
  }
  int ans = 0;
  for (int i = 1; i <= n; i++) {
    if (dist[i] == Integer.MAX_VALUE) return -1;
    ans = Math.max(ans, dist[i]);
  }
  return ans;
}
```

**Dry run.** 1→2 weight1,2→3 weight2: distances0,1,3 →delay3.

**Time and space complexity.** O((V+E) log(V+E)) time; O(V+E) space with lazy heap entries.

**Follow-up.** Why does a negative edge invalidate finalization?

## 166. Reconstruct Itinerary

**Hard** · [Problem](https://leetcode.com/problems/reconstruct-itinerary/) · [Compilable Java](java/P166.java)

**Approach and explanation.** Hierholzer’s algorithm consumes outgoing tickets in lexical order and prepends airports when no outgoing edge remains. Postorder repairs dead-end choices while preserving all tickets.

```java
List<String> findItinerary(List<List<String>> tickets) {
  Map<String, PriorityQueue<String>> g = new HashMap<>();
  for (List<String> t : tickets)
    g.computeIfAbsent(t.get(0), k -> new PriorityQueue<>()).add(t.get(1));
  LinkedList<String> out = new LinkedList<>();
  visit("JFK", g, out);
  return out;
}

void visit(String x, Map<String, PriorityQueue<String>> g, LinkedList<String> out) {
  PriorityQueue<String> q = g.get(x);
  while (q != null && !q.isEmpty()) visit(q.remove(), g, out);
  out.addFirst(x);
}
```

**Dry run.** JFK→KUL,JFK→NRT,NRT→JFK: KUL finishes first; final route JFK,NRT,JFK,KUL uses every ticket.

**Time and space complexity.** O(E log E) time; O(E) space.

**Follow-up.** Why does greedily appending the smallest destination directly fail?

## 167. Min Cost to Connect All Points

**Medium** · [Problem](https://leetcode.com/problems/min-cost-to-connect-all-points/) · [Compilable Java](java/P167.java)

**Approach and explanation.** Dense Prim tracks each unselected point’s cheapest connection to the existing tree. Select the cheapest point and update Manhattan distances without storing all edges.

```java
int minCostConnectPoints(int[][] points) {
  int n = points.length, total = 0;
  int[] best = new int[n];
  Arrays.fill(best, Integer.MAX_VALUE);
  best[0] = 0;
  boolean[] used = new boolean[n];
  for (int step = 0; step < n; step++) {
    int x = -1;
    for (int i = 0; i < n; i++) if (!used[i] && (x == -1 || best[i] < best[x])) x = i;
    used[x] = true;
    total += best[x];
    for (int y = 0; y < n; y++)
      if (!used[y])
        best[y] =
            Math.min(
                best[y],
                Math.abs(points[x][0] - points[y][0]) + Math.abs(points[x][1] - points[y][1]));
  }
  return total;
}
```

**Dry run.** (0,0),(2,0),(2,3): choose first; connect second at2, then third at3 →5.

**Time and space complexity.** O(n²) time; O(n) space.

**Follow-up.** When would a sparse edge representation favor heap-based Prim?

## 168. Swim In Rising Water

**Hard** · [Problem](https://leetcode.com/problems/swim-in-rising-water/) · [Compilable Java](java/P168.java)

**Approach and explanation.** Use a min heap ordered by the maximum elevation along the path. The first finalized visit to the destination minimizes required water level.

```java
int swimInWater(int[][] grid) {
  int n = grid.length;
  boolean[][] seen = new boolean[n][n];
  PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));
  q.add(new int[] {grid[0][0], 0, 0});
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  while (!q.isEmpty()) {
    int[] p = q.remove();
    int r = p[1], c = p[2];
    if (seen[r][c]) continue;
    seen[r][c] = true;
    if (r == n - 1 && c == n - 1) return p[0];
    for (int[] d : dirs) {
      int x = r + d[0], y = c + d[1];
      if (x >= 0 && y >= 0 && x < n && y < n && !seen[x][y])
        q.add(new int[] {Math.max(p[0], grid[x][y]), x, y});
    }
  }
  return -1;
}
```

**Dry run.** [[0,2],[1,3]]: path through1 still requires elevation3 →3.

**Time and space complexity.** O(n² log n) time; O(n²) space.

**Follow-up.** How can union-find connect cells in increasing elevation order?

## 169. Alien Dictionary

**Hard** · [Problem](https://leetcode.com/problems/alien-dictionary/) · [Compilable Java](java/P169.java)

**Approach and explanation.** Adjacent words constrain only their first differing characters. Reject a longer word preceding its exact prefix; topologically sort the deduplicated character graph.

```java
String alienOrder(String[] words) {
  Map<Character, Set<Character>> g = new HashMap<>();
  Map<Character, Integer> in = new HashMap<>();
  for (String w : words)
    for (char c : w.toCharArray()) {
      g.computeIfAbsent(c, k -> new HashSet<>());
      in.putIfAbsent(c, 0);
    }
  for (int i = 1; i < words.length; i++) {
    String a = words[i - 1], b = words[i];
    int j = 0;
    while (j < Math.min(a.length(), b.length()) && a.charAt(j) == b.charAt(j)) j++;
    if (j == Math.min(a.length(), b.length())) {
      if (a.length() > b.length()) return "";
    } else if (g.get(a.charAt(j)).add(b.charAt(j))) in.merge(b.charAt(j), 1, Integer::sum);
  }
  Queue<Character> q = new ArrayDeque<>();
  for (char c : in.keySet()) if (in.get(c) == 0) q.add(c);
  StringBuilder out = new StringBuilder();
  while (!q.isEmpty()) {
    char c = q.remove();
    out.append(c);
    for (char x : g.get(c)) if (in.merge(x, -1, Integer::sum) == 0) q.add(x);
  }
  return out.length() == in.size() ? out.toString() : "";
}
```

**Dry run.** wrt,wrf,er,ett,rftt imply t→f,w→e,r→t,e→r →wertf.

**Time and space complexity.** O(total characters+A²) time; O(A²) space for A distinct characters.

**Follow-up.** How would you detect whether the alien order is unique?

## 170. Cheapest Flights Within K Stops

**Medium** · [Problem](https://leetcode.com/problems/cheapest-flights-within-k-stops/) · [Compilable Java](java/P170.java)

**Approach and explanation.** Run k+1 Bellman–Ford rounds, reading only the previous round’s distances. This limits paths to at most k+1 edges instead of allowing unlimited in-round chaining.

```java
int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
  int inf = 1_000_000_000;
  int[] dist = new int[n];
  Arrays.fill(dist, inf);
  dist[src] = 0;
  for (int step = 0; step <= k; step++) {
    int[] next = dist.clone();
    for (int[] e : flights)
      if (dist[e[0]] != inf) next[e[1]] = Math.min(next[e[1]], dist[e[0]] + e[2]);
    dist = next;
  }
  return dist[dst] == inf ? -1 : dist[dst];
}
```

**Dry run.** 0→1 cost100,1→2 cost100,0→2 cost500,k0: one round gives500; k1 second round improves to200.

**Time and space complexity.** O((k+1)(V+E)) time; O(V) space.

**Follow-up.** Why can one cheapest cost per node be insufficient for a stop-constrained heap search?

## 171. Find Critical and Pseudo Critical Edges in Minimum Spanning Tree

**Hard** · [Problem](https://leetcode.com/problems/find-critical-and-pseudo-critical-edges-in-minimum-spanning-tree/) · [Compilable Java](java/P171.java)

**Approach and explanation.** Compute a baseline MST with Kruskal. An edge is critical if excluding it raises the MST weight or disconnects the graph; otherwise it is pseudo-critical if forcing it preserves the baseline weight.

```java
List<List<Integer>> findCriticalAndPseudoCriticalEdges(int n, int[][] edges) {
  int[][] a = new int[edges.length][4];
  for (int i = 0; i < a.length; i++) a[i] = new int[] {edges[i][0], edges[i][1], edges[i][2], i};
  Arrays.sort(a, Comparator.comparingInt(x -> x[2]));
  long base = mst(n, a, -1, -1);
  List<Integer> critical = new ArrayList<>(), pseudo = new ArrayList<>();
  for (int i = 0; i < a.length; i++) {
    if (mst(n, a, i, -1) > base) critical.add(a[i][3]);
    else if (mst(n, a, -1, i) == base) pseudo.add(a[i][3]);
  }
  return List.of(critical, pseudo);
}

long mst(int n, int[][] a, int skip, int force) {
  DSU d = new DSU(n);
  long sum = 0;
  int count = 0;
  if (force >= 0) {
    int[] e = a[force];
    if (d.union(e[0], e[1])) {
      sum += e[2];
      count++;
    }
  }
  for (int i = 0; i < a.length; i++)
    if (i != skip && i != force && d.union(a[i][0], a[i][1])) {
      sum += a[i][2];
      count++;
    }
  return count == n - 1 ? sum : Long.MAX_VALUE;
}

static class DSU {
  int[] p, size;

  DSU(int n) {
    p = new int[n];
    size = new int[n];
    for (int i = 0; i < n; i++) {
      p[i] = i;
      size[i] = 1;
    }
  }

  int find(int x) {
    while (x != p[x]) {
      p[x] = p[p[x]];
      x = p[x];
    }
    return x;
  }

  boolean union(int a, int b) {
    a = find(a);
    b = find(b);
    if (a == b) return false;
    if (size[a] < size[b]) {
      int t = a;
      a = b;
      b = t;
    }
    p[b] = a;
    size[a] += size[b];
    return true;
  }
}
```

**Dry run.** A triangle with all weights1 has baseline2; excluding any edge still costs2; forcing any edge also costs2 →all pseudo-critical.

**Time and space complexity.** O(E log E+E² α(V)) time; O(V+E) space.

**Follow-up.** How can weight-group bridges avoid recomputing an MST for every edge?

## 172. Build a Matrix With Conditions

**Hard** · [Problem](https://leetcode.com/problems/build-a-matrix-with-conditions/) · [Compilable Java](java/P172.java)

**Approach and explanation.** Topologically sort row and column precedence independently. Position each number at the intersection of its row-order position and column-order position. A cycle in either graph makes construction impossible.

```java
int[][] buildMatrix(int k, int[][] rowConditions, int[][] colConditions) {
  int[] rows = topo(k, rowConditions), cols = topo(k, colConditions);
  if (rows.length == 0 || cols.length == 0) return new int[0][0];
  int[] rp = new int[k + 1], cp = new int[k + 1];
  for (int i = 0; i < k; i++) {
    rp[rows[i]] = i;
    cp[cols[i]] = i;
  }
  int[][] out = new int[k][k];
  for (int x = 1; x <= k; x++) out[rp[x]][cp[x]] = x;
  return out;
}

int[] topo(int n, int[][] edges) {
  List<List<Integer>> g = new ArrayList<>();
  for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
  int[] in = new int[n + 1];
  for (int[] e : edges) {
    g.get(e[0]).add(e[1]);
    in[e[1]]++;
  }
  Queue<Integer> q = new ArrayDeque<>();
  for (int i = 1; i <= n; i++) if (in[i] == 0) q.add(i);
  int[] out = new int[n];
  int k = 0;
  while (!q.isEmpty()) {
    int x = q.remove();
    out[k++] = x;
    for (int y : g.get(x)) if (--in[y] == 0) q.add(y);
  }
  return k == n ? out : new int[0];
}
```

**Dry run.** k2,row1→2,col2→1: place1 at(0,1),2 at(1,0).

**Time and space complexity.** O(k²+R+C) time including output initialization; O(k²+R+C) space.

**Follow-up.** Why do independent row and column orders never conflict at a cell?

## 173. Greatest Common Divisor Traversal

**Hard** · [Problem](https://leetcode.com/problems/greatest-common-divisor-traversal/) · [Compilable Java](java/P173.java)

**Approach and explanation.** Two numbers connect when they share a prime factor. Factor each number and union its index with the first index that contained each factor. A value1 is isolated unless it is the only value.

```java
boolean canTraverseAllPairs(int[] nums) {
  if (nums.length == 1) return true;
  DSU d = new DSU(nums.length);
  Map<Integer, Integer> owner = new HashMap<>();
  for (int i = 0; i < nums.length; i++) {
    int x = nums[i];
    if (x == 1) return false;
    for (int p = 2; p <= x / p; p++)
      if (x % p == 0) {
        Integer prev = owner.putIfAbsent(p, i);
        if (prev != null) d.union(i, prev);
        while (x % p == 0) x /= p;
      }
    if (x > 1) {
      Integer prev = owner.putIfAbsent(x, i);
      if (prev != null) d.union(i, prev);
    }
  }
  for (int i = 1; i < nums.length; i++) if (d.find(i) != d.find(0)) return false;
  return true;
}

static class DSU {
  int[] p, size;

  DSU(int n) {
    p = new int[n];
    size = new int[n];
    for (int i = 0; i < n; i++) {
      p[i] = i;
      size[i] = 1;
    }
  }

  int find(int x) {
    while (x != p[x]) {
      p[x] = p[p[x]];
      x = p[x];
    }
    return x;
  }

  boolean union(int a, int b) {
    a = find(a);
    b = find(b);
    if (a == b) return false;
    if (size[a] < size[b]) {
      int t = a;
      a = b;
      b = t;
    }
    p[b] = a;
    size[a] += size[b];
    return true;
  }
}
```

**Dry run.** [2,3,6]: factor2 joins indices0,2; factor3 joins1,2 →connected.

**Time and space complexity.** O(n√M+n log M·α(n)) loose time bound; O(n+number of distinct prime factors) space.

**Follow-up.** How would a smallest-prime-factor sieve speed factorization?
