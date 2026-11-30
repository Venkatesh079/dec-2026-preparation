# 2-D Dynamic Programming

[Back to index](README.md)

## 191. Unique Paths

**Medium** · [Problem](https://leetcode.com/problems/unique-paths/) · [Compilable Java](java/P191.java)

**Approach and explanation.** A cell can be reached from above or left; a one-row DP retains above in dp[c] and left in dp[c−1].

```java
int uniquePaths(int m, int n) {
  int[] dp = new int[n];
  Arrays.fill(dp, 1);
  for (int r = 1; r < m; r++) for (int c = 1; c < n; c++) dp[c] += dp[c - 1];
  return dp[n - 1];
}
```

**Dry run.** m2,n3: initialize[1,1,1]; second row becomes[1,2,3] →3.

**Time and space complexity.** O(mn) time; O(n) space.

**Follow-up.** How would a combinatorial binomial coefficient compute the same count?

## 192. Unique Paths II

**Medium** · [Problem](https://leetcode.com/problems/unique-paths-ii/) · [Compilable Java](java/P192.java)

**Approach and explanation.** Use the path-count recurrence, but reset blocked cells to zero because no path may pass through them.

```java
int uniquePathsWithObstacles(int[][] a) {
  int[] dp = new int[a[0].length];
  dp[0] = 1;
  for (int[] row : a)
    for (int c = 0; c < row.length; c++) {
      if (row[c] == 1) dp[c] = 0;
      else if (c > 0) dp[c] += dp[c - 1];
    }
  return dp[dp.length - 1];
}
```

**Dry run.** [[0,0],[1,0]]: first row[1,1]; blocked lower-left resets0; lower-right stays1.

**Time and space complexity.** O(RC) time; O(C) space.

**Follow-up.** What happens if the start or destination is blocked?

## 193. Minimum Path Sum

**Medium** · [Problem](https://leetcode.com/problems/minimum-path-sum/) · [Compilable Java](java/P193.java)

**Approach and explanation.** The cheapest path to a cell adds its value to the cheaper reachable predecessor from above or left. Mutate the grid to store DP values.

```java
int minPathSum(int[][] a) {
  for (int r = 0; r < a.length; r++)
    for (int c = 0; c < a[0].length; c++) {
      if (r == 0 && c == 0) continue;
      int up = r > 0 ? a[r - 1][c] : Integer.MAX_VALUE,
          left = c > 0 ? a[r][c - 1] : Integer.MAX_VALUE;
      a[r][c] += Math.min(up, left);
    }
  return a[a.length - 1][a[0].length - 1];
}
```

**Dry run.** [[1,3],[2,1]] →[[1,4],[3,4]] →4.

**Time and space complexity.** O(RC) time; O(1) auxiliary space; mutates grid.

**Follow-up.** How would you reconstruct the path without another full DP table?

## 194. Longest Common Subsequence

**Medium** · [Problem](https://leetcode.com/problems/longest-common-subsequence/) · [Compilable Java](java/P194.java)

**Approach and explanation.** Matching suffix characters contribute one plus the diagonal state; otherwise skip one character from either string and choose the larger state.

```java
int longestCommonSubsequence(String a, String b) {
  int[][] dp = new int[a.length() + 1][b.length() + 1];
  for (int i = a.length() - 1; i >= 0; i--)
    for (int j = b.length() - 1; j >= 0; j--)
      dp[i][j] =
          a.charAt(i) == b.charAt(j)
              ? 1 + dp[i + 1][j + 1]
              : Math.max(dp[i + 1][j], dp[i][j + 1]);
  return dp[0][0];
}
```

**Dry run.** abcde/ace: match a,c,e →length3.

**Time and space complexity.** O(mn) time and space.

**Follow-up.** How would rolling rows reduce space, and what would reconstruction require?

## 195. Last Stone Weight II

**Medium** · [Problem](https://leetcode.com/problems/last-stone-weight-ii/) · [Compilable Java](java/P195.java)

**Approach and explanation.** Smashing corresponds to assigning stones to two groups and minimizing the absolute sum difference. Find the largest achievable subset sum at most half the total.

```java
int lastStoneWeightII(int[] stones) {
  int sum = Arrays.stream(stones).sum(), half = sum / 2;
  boolean[] dp = new boolean[half + 1];
  dp[0] = true;
  for (int x : stones) for (int s = half; s >= x; s--) dp[s] |= dp[s - x];
  for (int s = half; s >= 0; s--) if (dp[s]) return sum - 2 * s;
  return sum;
}
```

**Dry run.** [2,7,4,1,8,1],sum23: subset11 achievable; difference23−22=1.

**Time and space complexity.** O(nS) time; O(S) space, S total sum.

**Follow-up.** Why is it sufficient to search subset sums no larger than half?

## 196. Best Time to Buy And Sell Stock With Cooldown

**Medium** · [Problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/) · [Compilable Java](java/P196.java)

**Approach and explanation.** Track holding, just sold, and resting states. Buying is allowed only from yesterday’s rest state, enforcing the cooldown after a sale.

```java
int maxProfit(int[] prices) {
  int hold = Integer.MIN_VALUE / 2, sold = Integer.MIN_VALUE / 2, rest = 0;
  for (int p : prices) {
    int oldHold = hold, oldSold = sold;
    hold = Math.max(hold, rest - p);
    sold = oldHold + p;
    rest = Math.max(rest, oldSold);
  }
  return Math.max(rest, sold);
}
```

**Dry run.** [1,2,3,0,2]: buy1,sell2,cooldown,buy0,sell2 →3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How do additional cooldown days change the state?

## 197. Coin Change II

**Medium** · [Problem](https://leetcode.com/problems/coin-change-ii/) · [Compilable Java](java/P197.java)

**Approach and explanation.** Process coin types outside and sums ascending inside. This allows unlimited reuse of the current coin while counting each unordered combination once.

```java
int change(int amount, int[] coins) {
  int[] dp = new int[amount + 1];
  dp[0] = 1;
  for (int c : coins) for (int s = c; s <= amount; s++) dp[s] += dp[s - c];
  return dp[amount];
}
```

**Dry run.** amount5,coins[1,2,5]: ways to5 after1 is1, after2 is3, after5 is4.

**Time and space complexity.** O(amount·coinCount) time; O(amount) space.

**Follow-up.** Why does swapping loop order count ordered sequences?

## 198. Target Sum

**Medium** · [Problem](https://leetcode.com/problems/target-sum/) · [Compilable Java](java/P198.java)

**Approach and explanation.** If positive-signed numbers sum to P and all numbers sum to S, then 2P−S=target. Count subsets totaling (S+target)/2; descending updates use each position once, including zeros.

```java
int findTargetSumWays(int[] a, int target) {
  int sum = Arrays.stream(a).sum();
  if (Math.abs((long) target) > sum || ((sum + target) & 1) != 0) return 0;
  int p = (sum + target) / 2;
  int[] dp = new int[p + 1];
  dp[0] = 1;
  for (int x : a) for (int s = p; s >= x; s--) dp[s] += dp[s - x];
  return dp[p];
}
```

**Dry run.** [1,1,1,1,1],target3: P4; choose four of five →5.

**Time and space complexity.** O(nP) time; O(P) space.

**Follow-up.** Why does a zero double every achievable count?

## 199. Interleaving String

**Medium** · [Problem](https://leetcode.com/problems/interleaving-string/) · [Compilable Java](java/P199.java)

**Approach and explanation.** State(i,j) means the first i+j characters can be formed from prefixes of lengths i and j. Its last character must come from the corresponding end of one prefix.

```java
boolean isInterleave(String a, String b, String s) {
  if (a.length() + b.length() != s.length()) return false;
  boolean[][] dp = new boolean[a.length() + 1][b.length() + 1];
  dp[0][0] = true;
  for (int i = 0; i <= a.length(); i++)
    for (int j = 0; j <= b.length(); j++) {
      if (i > 0) dp[i][j] |= dp[i - 1][j] && a.charAt(i - 1) == s.charAt(i + j - 1);
      if (j > 0) dp[i][j] |= dp[i][j - 1] && b.charAt(j - 1) == s.charAt(i + j - 1);
    }
  return dp[a.length()][b.length()];
}
```

**Dry run.** ab/cd/acbd: choose a from first,c from second,b from first,d from second →true.

**Time and space complexity.** O(mn) time and space.

**Follow-up.** How can the table be reduced to one row?

## 200. Stone Game

**Medium** · [Problem](https://leetcode.com/problems/stone-game/) · [Compilable Java](java/P200.java)

**Approach and explanation.** Interval DP computes the best current-player score difference. Taking either end subtracts the opponent’s best difference on the remaining interval.

```java
boolean stoneGame(int[] a) {
  int n = a.length;
  int[][] dp = new int[n][n];
  for (int i = n - 1; i >= 0; i--) {
    dp[i][i] = a[i];
    for (int j = i + 1; j < n; j++) dp[i][j] = Math.max(a[i] - dp[i + 1][j], a[j] - dp[i][j - 1]);
  }
  return dp[0][n - 1] > 0;
}
```

**Dry run.** [5,3,4,5]: optimal first-player difference1 →true.

**Time and space complexity.** O(n²) time and space.

**Follow-up.** Under the original even-length, odd-total constraints, why can the first player always win?

## 201. Stone Game II

**Medium** · [Problem](https://leetcode.com/problems/stone-game-ii/) · [Compilable Java](java/P201.java)

**Approach and explanation.** Memoize the maximum stones the current player can obtain from suffix i with limit M. Taking x leaves the opponent its best score, so gain=suffixSum[i]−opponentScore.

```java
int stoneGameII(int[] piles) {
  int n = piles.length;
  int[] sum = new int[n + 1];
  for (int i = n - 1; i >= 0; i--) sum[i] = sum[i + 1] + piles[i];
  return game(0, 1, sum, new Integer[n][n + 1]);
}

int game(int i, int m, int[] sum, Integer[][] memo) {
  int n = sum.length - 1;
  if (i >= n) return 0;
  if (2 * m >= n - i) return sum[i];
  if (memo[i][m] != null) return memo[i][m];
  int best = 0;
  for (int x = 1; x <= 2 * m; x++)
    best = Math.max(best, sum[i] - game(i + x, Math.max(m, x), sum, memo));
  return memo[i][m] = best;
}
```

**Dry run.** [2,7,9,4,4]: optimal play from i0,M1 gives first player10.

**Time and space complexity.** O(n³) time; O(n²) memo space and O(n) stack.

**Follow-up.** Why can the current player take the whole suffix when 2M covers it?

## 202. Longest Increasing Path In a Matrix

**Hard** · [Problem](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/) · [Compilable Java](java/P202.java)

**Approach and explanation.** Strictly increasing moves form a DAG. Memoized DFS returns one plus the longest valid neighbor path, computing each cell once.

```java
int longestIncreasingPath(int[][] a) {
  int[][] memo = new int[a.length][a[0].length];
  int best = 0;
  for (int r = 0; r < a.length; r++)
    for (int c = 0; c < a[0].length; c++) best = Math.max(best, path(a, r, c, memo));
  return best;
}

int path(int[][] a, int r, int c, int[][] memo) {
  if (memo[r][c] > 0) return memo[r][c];
  int best = 1;
  int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
  for (int[] d : dirs) {
    int x = r + d[0], y = c + d[1];
    if (x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y] > a[r][c])
      best = Math.max(best, 1 + path(a, x, y, memo));
  }
  return memo[r][c] = best;
}
```

**Dry run.** [[1,2],[4,3]]:1→2→3→4 gives4.

**Time and space complexity.** O(RC) time and space including recursion.

**Follow-up.** Why is a visited-on-current-path set unnecessary?

## 203. Distinct Subsequences

**Hard** · [Problem](https://leetcode.com/problems/distinct-subsequences/) · [Compilable Java](java/P203.java)

**Approach and explanation.** For each source character, update target-prefix counts backward. Matching characters contribute the count for the target prefix one shorter. BigInteger avoids overflow in intermediate counts.

```java
int numDistinct(String s, String t) {
  java.math.BigInteger[] dp = new java.math.BigInteger[t.length() + 1];
  Arrays.fill(dp, java.math.BigInteger.ZERO);
  dp[0] = java.math.BigInteger.ONE;
  for (char c : s.toCharArray())
    for (int j = t.length(); j >= 1; j--) if (c == t.charAt(j - 1)) dp[j] = dp[j].add(dp[j - 1]);
  return dp[t.length()].intValueExact();
}
```

**Dry run.** rabbbit→rabbit: the extra b can be omitted in three ways →3.

**Time and space complexity.** O(mn) big-integer additions; O(n) counters, whose bit lengths may grow with m.

**Follow-up.** Why must target indices be visited backward?

## 204. Edit Distance

**Medium** · [Problem](https://leetcode.com/problems/edit-distance/) · [Compilable Java](java/P204.java)

**Approach and explanation.** Equal last characters require no new edit. Otherwise choose deletion, insertion, or replacement and add one to the corresponding prefix distance.

```java
int minDistance(String a, String b) {
  int m = a.length(), n = b.length();
  int[][] dp = new int[m + 1][n + 1];
  for (int i = 0; i <= m; i++) dp[i][0] = i;
  for (int j = 0; j <= n; j++) dp[0][j] = j;
  for (int i = 1; i <= m; i++)
    for (int j = 1; j <= n; j++)
      dp[i][j] =
          a.charAt(i - 1) == b.charAt(j - 1)
              ? dp[i - 1][j - 1]
              : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
  return dp[m][n];
}
```

**Dry run.** horse→ros: replace h→r,delete extra r,delete e →3.

**Time and space complexity.** O(mn) time and space.

**Follow-up.** How do weighted edit costs alter the recurrence?

## 205. Burst Balloons

**Hard** · [Problem](https://leetcode.com/problems/burst-balloons/) · [Compilable Java](java/P205.java)

**Approach and explanation.** Choose the last balloon burst inside each open interval. Its boundary neighbors are then fixed, allowing the left and right subintervals to be solved independently.

```java
int maxCoins(int[] nums) {
  int n = nums.length;
  int[] a = new int[n + 2];
  a[0] = a[n + 1] = 1;
  System.arraycopy(nums, 0, a, 1, n);
  int[][] dp = new int[n + 2][n + 2];
  for (int len = 1; len <= n; len++)
    for (int l = 1; l + len - 1 <= n; l++) {
      int r = l + len - 1;
      for (int k = l; k <= r; k++)
        dp[l][r] = Math.max(dp[l][r], dp[l][k - 1] + a[l - 1] * a[k] * a[r + 1] + dp[k + 1][r]);
    }
  return dp[1][n];
}
```

**Dry run.** [3,1,5,8]: burst1 for15,5 for120,3 for24,8 for8 →167.

**Time and space complexity.** O(n³) time; O(n²) space.

**Follow-up.** Why does choosing the first balloon fail to separate independent intervals?

## 206. Regular Expression Matching

**Hard** · [Problem](https://leetcode.com/problems/regular-expression-matching/) · [Compilable Java](java/P206.java)

**Approach and explanation.** Suffix DP matches one character normally. When the next pattern character is star, either skip the entire atom-star pair or consume one matching input character and retain the pair.

```java
boolean isMatch(String s, String p) {
  int m = s.length(), n = p.length();
  boolean[][] dp = new boolean[m + 1][n + 1];
  dp[m][n] = true;
  for (int i = m; i >= 0; i--)
    for (int j = n - 1; j >= 0; j--) {
      boolean first = i < m && (p.charAt(j) == '.' || p.charAt(j) == s.charAt(i));
      if (j + 1 < n && p.charAt(j + 1) == '*') dp[i][j] = dp[i][j + 2] || (first && dp[i + 1][j]);
      else dp[i][j] = first && dp[i + 1][j + 1];
    }
  return dp[0][0];
}
```

**Dry run.** aab with c*a*b: skip c*,consume two as with a*,then b →true.

**Time and space complexity.** O(mn) time and space.

**Follow-up.** How would plus or question-mark quantifiers change transitions?
