# Graphs

[Back to index](README.md)

## 143. Island Perimeter

**Easy** · [Problem](https://leetcode.com/problems/island-perimeter/) · [Compilable Java](java/P143.java)

**Approach and explanation.** Each land cell contributes four sides; subtract one for each adjacent land neighbor because that side is internal.

```java
int islandPerimeter(int[][] a) {
  int ans = 0;
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  for (int r = 0; r < a.length; r++)
    for (int c = 0; c < a[0].length; c++)
      if (a[r][c] == 1) {
        ans += 4;
        for (int[] d : dirs) {
          int x = r + d[0], y = c + d[1];
          if (x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y] == 1) ans--;
        }
      }
  return ans;
}
```

**Dry run.** [[1,1]]: two cells contribute8, two directed shared sides subtract2 →6.

**Time and space complexity.** O(RC) time; O(1) space.

**Follow-up.** How would you distinguish lake shoreline from external perimeter?

## 144. Verifying An Alien Dictionary

**Easy** · [Problem](https://leetcode.com/problems/verifying-an-alien-dictionary/) · [Compilable Java](java/P144.java)

**Approach and explanation.** Translate characters to alien ranks. Compare adjacent words at their first differing character; if no difference exists, the shorter word must come first.

```java
boolean isAlienSorted(String[] words, String order) {
  int[] rank = new int[26];
  for (int i = 0; i < 26; i++) rank[order.charAt(i) - 'a'] = i;
  for (int i = 1; i < words.length; i++) {
    String a = words[i - 1], b = words[i];
    int j = 0;
    while (j < Math.min(a.length(), b.length()) && a.charAt(j) == b.charAt(j)) j++;
    if (j == Math.min(a.length(), b.length())) {
      if (a.length() > b.length()) return false;
    } else if (rank[a.charAt(j) - 'a'] > rank[b.charAt(j) - 'a']) return false;
  }
  return true;
}
```

**Dry run.** apple before app fails because all compared characters agree but the first word is longer.

**Time and space complexity.** O(total compared characters+26) time; O(1) space.

**Follow-up.** How does inferring the order differ from verifying a supplied order?

## 145. Find the Town Judge

**Easy** · [Problem](https://leetcode.com/problems/find-the-town-judge/) · [Compilable Java](java/P145.java)

**Approach and explanation.** Subtract one score for each outgoing trust edge and add one for each incoming edge. The judge alone can have score n−1 under the distinct-edge constraints.

```java
int findJudge(int n, int[][] trust) {
  int[] score = new int[n + 1];
  for (int[] e : trust) {
    score[e[0]]--;
    score[e[1]]++;
  }
  for (int i = 1; i <= n; i++) if (score[i] == n - 1) return i;
  return -1;
}
```

**Dry run.** n3,trust1→3,2→3: scores−1,−1,2 →judge3.

**Time and space complexity.** O(n+E) time; O(n) space.

**Follow-up.** What validation is needed if duplicate trust edges are allowed?

## 146. Number of Islands

**Medium** · [Problem](https://leetcode.com/problems/number-of-islands/) · [Compilable Java](java/P146.java)

**Approach and explanation.** Each unvisited land cell starts one island. Flood-fill its four-connected component and mark it water to avoid recounting. Mutates the grid.

```java
int numIslands(char[][] a) {
  int count = 0;
  for (int r = 0; r < a.length; r++)
    for (int c = 0; c < a[0].length; c++)
      if (a[r][c] == '1') {
        count++;
        flood(a, r, c);
      }
  return count;
}

void flood(char[][] a, int r, int c) {
  if (r < 0 || c < 0 || r == a.length || c == a[0].length || a[r][c] != '1') return;
  a[r][c] = '0';
  flood(a, r + 1, c);
  flood(a, r - 1, c);
  flood(a, r, c + 1);
  flood(a, r, c - 1);
}
```

**Dry run.** [[1,1,0],[0,0,1]]: first fill marks the left pair; second fill marks isolated right cell →2.

**Time and space complexity.** O(RC) time; O(RC) worst-case recursion space.

**Follow-up.** How would an iterative stack handle a large connected island?

## 147. Max Area of Island

**Medium** · [Problem](https://leetcode.com/problems/max-area-of-island/) · [Compilable Java](java/P147.java)

**Approach and explanation.** Flood-fill each land component and sum one per visited cell; keep the largest component sum. Mutates land to water.

```java
int maxAreaOfIsland(int[][] a) {
  int best = 0;
  for (int r = 0; r < a.length; r++)
    for (int c = 0; c < a[0].length; c++) best = Math.max(best, area(a, r, c));
  return best;
}

int area(int[][] a, int r, int c) {
  if (r < 0 || c < 0 || r == a.length || c == a[0].length || a[r][c] == 0) return 0;
  a[r][c] = 0;
  return 1 + area(a, r + 1, c) + area(a, r - 1, c) + area(a, r, c + 1) + area(a, r, c - 1);
}
```

**Dry run.** [[1,1,0],[0,1,0],[0,0,1]]: areas3 and1 →3.

**Time and space complexity.** O(RC) time; O(RC) recursion space.

**Follow-up.** How would union-find support adding new land cells?

## 148. Clone Graph

**Medium** · [Problem](https://leetcode.com/problems/clone-graph/) · [Compilable Java](java/P148.java)

**Approach and explanation.** Memoize a clone before traversing its neighbors. This breaks cycles and preserves shared references.

```java
Node cloneGraph(Node node) {
  return clone(node, new IdentityHashMap<>());
}

Node clone(Node n, Map<Node, Node> map) {
  if (n == null) return null;
  if (map.containsKey(n)) return map.get(n);
  Node copy = new Node(n.val);
  map.put(n, copy);
  for (Node x : n.neighbors) copy.neighbors.add(clone(x, map));
  return copy;
}
```

**Dry run.** A↔B: allocate A′, then B′; B’s edge finds existing A′ →A′↔B′.

**Time and space complexity.** O(V+E) time; O(V) auxiliary plus cloned graph.

**Follow-up.** Why should the map use node identity rather than node values?

## 149. Walls And Gates

**Medium** · [Problem](https://leetcode.com/problems/walls-and-gates/) · [Compilable Java](java/P149.java)

**Approach and explanation.** Start BFS simultaneously from every gate. The first visit to an empty room is its shortest distance to any gate. Walls and already reached cells are skipped.

```java
void wallsAndGates(int[][] rooms) {
  Queue<int[]> q = new ArrayDeque<>();
  for (int r = 0; r < rooms.length; r++)
    for (int c = 0; c < rooms[0].length; c++) if (rooms[r][c] == 0) q.add(new int[] {r, c});
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  while (!q.isEmpty()) {
    int[] p = q.remove();
    for (int[] d : dirs) {
      int r = p[0] + d[0], c = p[1] + d[1];
      if (r >= 0
          && c >= 0
          && r < rooms.length
          && c < rooms[0].length
          && rooms[r][c] == Integer.MAX_VALUE) {
        rooms[r][c] = rooms[p[0]][p[1]] + 1;
        q.add(new int[] {r, c});
      }
    }
  }
}
```

**Dry run.** [0,INF,INF] starts queue at0; assign neighbor1 then next2 →[0,1,2].

**Time and space complexity.** O(RC) time and queue space.

**Follow-up.** Why is running a separate BFS from every room wasteful?

## 150. Rotting Oranges

**Medium** · [Problem](https://leetcode.com/problems/rotting-oranges/) · [Compilable Java](java/P150.java)

**Approach and explanation.** Multi-source BFS starts from all rotten oranges. Each level consumes one minute; count fresh oranges so unreachable survivors can be detected. Mutates the grid.

```java
int orangesRotting(int[][] a) {
  Queue<int[]> q = new ArrayDeque<>();
  int fresh = 0, time = 0;
  for (int r = 0; r < a.length; r++)
    for (int c = 0; c < a[0].length; c++) {
      if (a[r][c] == 2) q.add(new int[] {r, c});
      if (a[r][c] == 1) fresh++;
    }
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  while (fresh > 0 && !q.isEmpty()) {
    for (int k = q.size(); k > 0; k--) {
      int[] p = q.remove();
      for (int[] d : dirs) {
        int r = p[0] + d[0], c = p[1] + d[1];
        if (r >= 0 && c >= 0 && r < a.length && c < a[0].length && a[r][c] == 1) {
          a[r][c] = 2;
          fresh--;
          q.add(new int[] {r, c});
        }
      }
    }
    time++;
  }
  return fresh == 0 ? time : -1;
}
```

**Dry run.** [[2,1,1]]: minute1 rots middle; minute2 rots last →2.

**Time and space complexity.** O(RC) time and space.

**Follow-up.** What changes when spread times differ per edge?

## 151. Pacific Atlantic Water Flow

**Medium** · [Problem](https://leetcode.com/problems/pacific-atlantic-water-flow/) · [Compilable Java](java/P151.java)

**Approach and explanation.** Reverse the water direction: flood uphill or level from each ocean’s borders. Cells reached by both floods can flow to both oceans.

```java
List<List<Integer>> pacificAtlantic(int[][] a) {
  int r = a.length, c = a[0].length;
  boolean[][] p = new boolean[r][c], q = new boolean[r][c];
  for (int i = 0; i < r; i++) {
    flow(a, i, 0, p);
    flow(a, i, c - 1, q);
  }
  for (int j = 0; j < c; j++) {
    flow(a, 0, j, p);
    flow(a, r - 1, j, q);
  }
  List<List<Integer>> out = new ArrayList<>();
  for (int i = 0; i < r; i++)
    for (int j = 0; j < c; j++) if (p[i][j] && q[i][j]) out.add(List.of(i, j));
  return out;
}

void flow(int[][] a, int r, int c, boolean[][] seen) {
  if (seen[r][c]) return;
  seen[r][c] = true;
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  for (int[] d : dirs) {
    int x = r + d[0], y = c + d[1];
    if (x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y] >= a[r][c])
      flow(a, x, y, seen);
  }
}
```

**Dry run.** [[1,2],[4,3]]: top/right2 and bottom-left4 and bottom-right3 reach both; top-left1 reaches only Pacific.

**Time and space complexity.** O(RC) time and space.

**Follow-up.** Why does reversing the reachability direction avoid starting from every cell?

## 152. Surrounded Regions

**Medium** · [Problem](https://leetcode.com/problems/surrounded-regions/) · [Compilable Java](java/P152.java)

**Approach and explanation.** Mark every O connected to the border as safe. Flip unmarked Os to X, then restore the safe markers.

```java
void solve(char[][] b) {
  if (b.length == 0) return;
  int r = b.length, c = b[0].length;
  for (int i = 0; i < r; i++) {
    safe(b, i, 0);
    safe(b, i, c - 1);
  }
  for (int j = 0; j < c; j++) {
    safe(b, 0, j);
    safe(b, r - 1, j);
  }
  for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) b[i][j] = b[i][j] == '#' ? 'O' : 'X';
}

void safe(char[][] b, int r, int c) {
  if (r < 0 || c < 0 || r == b.length || c == b[0].length || b[r][c] != 'O') return;
  b[r][c] = '#';
  safe(b, r + 1, c);
  safe(b, r - 1, c);
  safe(b, r, c + 1);
  safe(b, r, c - 1);
}
```

**Dry run.** A center O enclosed by X has no border path →X; an O connected to a border O survives.

**Time and space complexity.** O(RC) time and recursion space.

**Follow-up.** How would a dummy boundary node support a union-find solution?

## 153. Open The Lock

**Medium** · [Problem](https://leetcode.com/problems/open-the-lock/) · [Compilable Java](java/P153.java)

**Approach and explanation.** BFS over the 10,000 lock states; turning one wheel creates an unweighted edge. Put deadends and visited states in one blocked set.

```java
int openLock(String[] deadends, String target) {
  Set<String> seen = new HashSet<>(Arrays.asList(deadends));
  if (!seen.add("0000")) return -1;
  Queue<String> q = new ArrayDeque<>();
  q.add("0000");
  int steps = 0;
  while (!q.isEmpty()) {
    for (int k = q.size(); k > 0; k--) {
      String s = q.remove();
      if (s.equals(target)) return steps;
      for (int i = 0; i < 4; i++)
        for (int d : new int[] {-1, 1}) {
          char[] a = s.toCharArray();
          a[i] = (char) ('0' + (a[i] - '0' + d + 10) % 10);
          String next = new String(a);
          if (seen.add(next)) q.add(next);
        }
    }
    steps++;
  }
  return -1;
}
```

**Dry run.** target0001 with no deadends: 0000 generates0001 in one turn →1.

**Time and space complexity.** O(10^4·4·10) loose time bound; O(10^4) space for fixed four-wheel locks.

**Follow-up.** How can bidirectional BFS reduce explored states?

## 154. Course Schedule

**Medium** · [Problem](https://leetcode.com/problems/course-schedule/) · [Compilable Java](java/P154.java)

**Approach and explanation.** Kahn’s topological sort repeatedly removes courses with zero remaining prerequisites. A cycle leaves some courses unprocessed.

```java
boolean canFinish(int numCourses, int[][] prerequisites) {
  return order(numCourses, prerequisites).length == numCourses;
}

int[] order(int n, int[][] edges) {
  List<List<Integer>> g = new ArrayList<>();
  for (int i = 0; i < n; i++) g.add(new ArrayList<>());
  int[] in = new int[n];
  for (int[] e : edges) {
    g.get(e[1]).add(e[0]);
    in[e[0]]++;
  }
  Queue<Integer> q = new ArrayDeque<>();
  for (int i = 0; i < n; i++) if (in[i] == 0) q.add(i);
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

**Dry run.** 2 courses, [1,0]: queue0; remove0 frees1; both processed →true.

**Time and space complexity.** O(V+E) time and space.

**Follow-up.** How would a three-color DFS detect cycles?

## 155. Course Schedule II

**Medium** · [Problem](https://leetcode.com/problems/course-schedule-ii/) · [Compilable Java](java/P155.java)

**Approach and explanation.** Emit each zero-indegree course as Kahn’s algorithm removes it. Return an empty order if a cycle prevents processing all courses.

```java
int[] findOrder(int numCourses, int[][] prerequisites) {
  return order(numCourses, prerequisites);
}

int[] order(int n, int[][] edges) {
  List<List<Integer>> g = new ArrayList<>();
  for (int i = 0; i < n; i++) g.add(new ArrayList<>());
  int[] in = new int[n];
  for (int[] e : edges) {
    g.get(e[1]).add(e[0]);
    in[e[0]]++;
  }
  Queue<Integer> q = new ArrayDeque<>();
  for (int i = 0; i < n; i++) if (in[i] == 0) q.add(i);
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

**Dry run.** [1,0],[2,0]: start0; then1 and2 become available →[0,1,2].

**Time and space complexity.** O(V+E) time and space.

**Follow-up.** How would a min heap produce the lexicographically smallest order?

## 156. Graph Valid Tree

**Medium** · [Problem](https://leetcode.com/problems/graph-valid-tree/) · [Compilable Java](java/P156.java)

**Approach and explanation.** An undirected tree must have n−1 edges and no cycle. Union-find rejects an edge whose endpoints are already connected.

```java
boolean validTree(int n, int[][] edges) {
  if (edges.length != n - 1) return false;
  DSU d = new DSU(n);
  for (int[] e : edges) if (!d.union(e[0], e[1])) return false;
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

**Dry run.** n3,edges0−1,1−2: two successful unions and n−1 edges →true.

**Time and space complexity.** O(V+E α(V)) time; O(V) space.

**Follow-up.** Why do n−1 edges plus acyclicity imply connectivity?

## 157. Course Schedule IV

**Medium** · [Problem](https://leetcode.com/problems/course-schedule-iv/) · [Compilable Java](java/P157.java)

**Approach and explanation.** Compute transitive closure: after processing intermediate k, reach[i][j] includes paths whose intermediate vertices lie in 0..k.

```java
List<Boolean> checkIfPrerequisite(int n, int[][] prerequisites, int[][] queries) {
  boolean[][] reach = new boolean[n][n];
  for (int[] e : prerequisites) reach[e[0]][e[1]] = true;
  for (int k = 0; k < n; k++)
    for (int i = 0; i < n; i++)
      for (int j = 0; j < n; j++) reach[i][j] |= reach[i][k] && reach[k][j];
  List<Boolean> out = new ArrayList<>();
  for (int[] q : queries) out.add(reach[q[0]][q[1]]);
  return out;
}
```

**Dry run.** 0→1,1→2: processing1 establishes0→2; query[0,2] →true.

**Time and space complexity.** O(V³+Q) time; O(V²) space.

**Follow-up.** How could DAG ancestor bitsets improve performance?

## 158. Number of Connected Components In An Undirected Graph

**Medium** · [Problem](https://leetcode.com/problems/number-of-connected-components-in-an-undirected-graph/) · [Compilable Java](java/P158.java)

**Approach and explanation.** Start with n singleton components. Every successful union reduces the component count by one; redundant edges leave it unchanged.

```java
int countComponents(int n, int[][] edges) {
  DSU d = new DSU(n);
  for (int[] e : edges) if (d.union(e[0], e[1])) n--;
  return n;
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

**Dry run.** n5,edges0−1,1−2,3−4: 5→4→3→2 components.

**Time and space complexity.** O(V+E α(V)) time; O(V) space.

**Follow-up.** How would you answer connectivity queries interleaved with insertions?

## 159. Redundant Connection

**Medium** · [Problem](https://leetcode.com/problems/redundant-connection/) · [Compilable Java](java/P159.java)

**Approach and explanation.** The first edge whose endpoints already share a representative closes the unique cycle. Processing in input order returns the required removable edge.

```java
int[] findRedundantConnection(int[][] edges) {
  DSU d = new DSU(edges.length + 1);
  for (int[] e : edges) if (!d.union(e[0], e[1])) return e;
  return new int[0];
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

**Dry run.** [1,2],[1,3],[2,3]: first two merge; third already connected →[2,3].

**Time and space complexity.** O(n α(n)) time; O(n) space.

**Follow-up.** Why does the directed version need additional cases?

## 160. Accounts Merge

**Medium** · [Problem](https://leetcode.com/problems/accounts-merge/) · [Compilable Java](java/P160.java)

**Approach and explanation.** Map every email to an account index; shared emails union accounts. Group each distinct email by representative, sort emails, then prepend the representative account name.

```java
List<List<String>> accountsMerge(List<List<String>> accounts) {
  DSU d = new DSU(accounts.size());
  Map<String, Integer> owner = new HashMap<>();
  for (int i = 0; i < accounts.size(); i++)
    for (int j = 1; j < accounts.get(i).size(); j++) {
      Integer prev = owner.putIfAbsent(accounts.get(i).get(j), i);
      if (prev != null) d.union(i, prev);
    }
  Map<Integer, List<String>> groups = new HashMap<>();
  for (String email : owner.keySet())
    groups.computeIfAbsent(d.find(owner.get(email)), k -> new ArrayList<>()).add(email);
  List<List<String>> out = new ArrayList<>();
  for (int root : groups.keySet()) {
    List<String> emails = groups.get(root);
    Collections.sort(emails);
    emails.add(0, accounts.get(root).get(0));
    out.add(emails);
  }
  return out;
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

**Dry run.** John:a,b and John:b,c union through b →[John,a,b,c].

**Time and space complexity.** O(E α(A)+E log E) time; O(A+E) space.

**Follow-up.** What if merged accounts disagree on the person’s name?

## 161. Evaluate Division

**Medium** · [Problem](https://leetcode.com/problems/evaluate-division/) · [Compilable Java](java/P161.java)

**Approach and explanation.** Build reciprocal weighted edges. DFS multiplies ratios along a path, using a visited set to stop cycles; unknown variables yield −1.

```java
double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
  Map<String, Map<String, Double>> g = new HashMap<>();
  for (int i = 0; i < values.length; i++) {
    String a = equations.get(i).get(0), b = equations.get(i).get(1);
    g.computeIfAbsent(a, k -> new HashMap<>()).put(b, values[i]);
    g.computeIfAbsent(b, k -> new HashMap<>()).put(a, 1 / values[i]);
  }
  double[] out = new double[queries.size()];
  for (int i = 0; i < out.length; i++)
    out[i] = ratio(g, queries.get(i).get(0), queries.get(i).get(1), new HashSet<>());
  return out;
}

double ratio(Map<String, Map<String, Double>> g, String a, String b, Set<String> seen) {
  if (!g.containsKey(a) || !g.containsKey(b) || !seen.add(a)) return -1;
  if (a.equals(b)) return 1;
  for (Map.Entry<String, Double> e : g.get(a).entrySet()) {
    double tail = ratio(g, e.getKey(), b, seen);
    if (tail != -1) return e.getValue() * tail;
  }
  return -1;
}
```

**Dry run.** a/b2,b/c3 → a/c path product2×3=6; c/a=1/6.

**Time and space complexity.** O(E+Q(V+E)) time; O(V+E) space.

**Follow-up.** How can weighted union-find answer many queries faster?

## 162. Minimum Height Trees

**Medium** · [Problem](https://leetcode.com/problems/minimum-height-trees/) · [Compilable Java](java/P162.java)

**Approach and explanation.** Repeatedly peel all current leaves. The final one or two vertices are the tree centers and minimize maximum distance to other vertices.

```java
List<Integer> findMinHeightTrees(int n, int[][] edges) {
  if (n == 1) return new ArrayList<>(List.of(0));
  List<List<Integer>> g = new ArrayList<>();
  for (int i = 0; i < n; i++) g.add(new ArrayList<>());
  int[] degree = new int[n];
  for (int[] e : edges) {
    g.get(e[0]).add(e[1]);
    g.get(e[1]).add(e[0]);
    degree[e[0]]++;
    degree[e[1]]++;
  }
  Queue<Integer> q = new ArrayDeque<>();
  for (int i = 0; i < n; i++) if (degree[i] == 1) q.add(i);
  while (n > 2) {
    int count = q.size();
    n -= count;
    while (count-- > 0) {
      int x = q.remove();
      for (int y : g.get(x)) if (--degree[y] == 1) q.add(y);
    }
  }
  return new ArrayList<>(q);
}
```

**Dry run.** 0−1−2−3: remove0,3 →centers1,2.

**Time and space complexity.** O(V+E) time and space for a tree.

**Follow-up.** How are centers related to the midpoint of a diameter?

## 163. Word Ladder

**Hard** · [Problem](https://leetcode.com/problems/word-ladder/) · [Compilable Java](java/P163.java)

**Approach and explanation.** BFS generates all one-letter mutations that remain in the dictionary. Removing words when enqueued prevents repeated visits; BFS levels count words in the sequence.

```java
int ladderLength(String beginWord, String endWord, List<String> wordList) {
  Set<String> remaining = new HashSet<>(wordList);
  if (!remaining.contains(endWord)) return 0;
  Queue<String> q = new ArrayDeque<>();
  q.add(beginWord);
  remaining.remove(beginWord);
  int length = 1;
  while (!q.isEmpty()) {
    for (int k = q.size(); k > 0; k--) {
      String s = q.remove();
      if (s.equals(endWord)) return length;
      char[] a = s.toCharArray();
      for (int i = 0; i < a.length; i++) {
        char old = a[i];
        for (char c = 'a'; c <= 'z'; c++) {
          a[i] = c;
          String next = new String(a);
          if (remaining.remove(next)) q.add(next);
        }
        a[i] = old;
      }
    }
    length++;
  }
  return 0;
}
```

**Dry run.** hit→hot→dot→dog→cog has5 words; all one-step alternatives are explored before longer paths.

**Time and space complexity.** O(N·26L²) time including new String/hash costs; O(NL) space.

**Follow-up.** How does bidirectional BFS reduce the search frontier?
