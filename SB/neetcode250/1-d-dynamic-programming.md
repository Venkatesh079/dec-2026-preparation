# 1-D Dynamic Programming

[Back to index](README.md)

## 174. Climbing Stairs

**Easy** · [Problem](https://leetcode.com/problems/climbing-stairs/) · [Compilable Java](java/P174.java)

**Approach and explanation.** The last move is one step or two, so ways[i]=ways[i−1]+ways[i−2]. Keep only the previous two states.

```java
int climbStairs(int n) {
  int a = 1, b = 1;
  for (int i = 2; i <= n; i++) {
    int c = a + b;
    a = b;
    b = c;
  }
  return b;
}
```

**Dry run.** n4: ways1=1,ways2=2,ways3=3,ways4=5.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would matrix exponentiation handle extremely large n?

## 175. Min Cost Climbing Stairs

**Easy** · [Problem](https://leetcode.com/problems/min-cost-climbing-stairs/) · [Compilable Java](java/P175.java)

**Approach and explanation.** The cheapest way to reach step i comes from i−1 or i−2 after paying that predecessor’s cost. The top has no cost.

```java
int minCostClimbingStairs(int[] cost) {
  int a = 0, b = 0;
  for (int i = 2; i <= cost.length; i++) {
    int next = Math.min(b + cost[i - 1], a + cost[i - 2]);
    a = b;
    b = next;
  }
  return b;
}
```

**Dry run.** [10,15,20]: dp2=min15,10=10; dp3=min30,15=15.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you reconstruct the chosen steps?

## 176. N-th Tribonacci Number

**Easy** · [Problem](https://leetcode.com/problems/n-th-tribonacci-number/) · [Compilable Java](java/P176.java)

**Approach and explanation.** Each Tribonacci value sums the previous three values, maintained as a rolling window.

```java
int tribonacci(int n) {
  if (n == 0) return 0;
  int a = 0, b = 1, c = 1;
  for (int i = 3; i <= n; i++) {
    int d = a + b + c;
    a = b;
    b = c;
    c = d;
  }
  return c;
}
```

**Dry run.** T0=0,T1=1,T2=1 →T3=2,T4=4.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** What overflow boundary follows from returning int?

## 177. House Robber

**Medium** · [Problem](https://leetcode.com/problems/house-robber/) · [Compilable Java](java/P177.java)

**Approach and explanation.** For each house, either skip it and retain the previous best, or take it plus the best ending before its neighbor.

```java
int rob(int[] nums) {
  return range(nums, 0, nums.length);
}

int range(int[] a, int l, int r) {
  int prev = 0, best = 0;
  for (int i = l; i < r; i++) {
    int next = Math.max(best, prev + a[i]);
    prev = best;
    best = next;
  }
  return best;
}
```

**Dry run.** [2,7,9,3,1]: best2,7,11,11,12.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you return the robbed indices?

## 178. House Robber II

**Medium** · [Problem](https://leetcode.com/problems/house-robber-ii/) · [Compilable Java](java/P178.java)

**Approach and explanation.** The first and last houses cannot both be taken. Solve two linear ranges, excluding the last or excluding the first, and choose the larger.

```java
int rob(int[] nums) {
  if (nums.length == 1) return nums[0];
  return Math.max(range(nums, 0, nums.length - 1), range(nums, 1, nums.length));
}

int range(int[] a, int l, int r) {
  int prev = 0, best = 0;
  for (int i = l; i < r; i++) {
    int next = Math.max(best, prev + a[i]);
    prev = best;
    best = next;
  }
  return best;
}
```

**Dry run.** [2,3,2]: exclude last gives3; exclude first gives3 →3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why must the single-house case be handled separately?

## 179. Longest Palindromic Substring

**Medium** · [Problem](https://leetcode.com/problems/longest-palindromic-substring/) · [Compilable Java](java/P179.java)

**Approach and explanation.** Expand around every odd and even palindrome center. Keep the longest successfully matched range.

```java
String longestPalindrome(String s) {
  int start = 0, best = 0;
  for (int c = 0; c < 2 * s.length() - 1; c++) {
    int l = c / 2, r = l + c % 2;
    while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
      if (r - l + 1 > best) {
        best = r - l + 1;
        start = l;
      }
      l--;
      r++;
    }
  }
  return s.substring(start, start + best);
}
```

**Dry run.** cbbd: even center between the two bs expands to bb; surrounding c/d mismatch →bb.

**Time and space complexity.** O(n²) time; O(1) auxiliary space excluding substring output.

**Follow-up.** How does Manacher’s algorithm achieve linear time?

## 180. Palindromic Substrings

**Medium** · [Problem](https://leetcode.com/problems/palindromic-substrings/) · [Compilable Java](java/P180.java)

**Approach and explanation.** Each successful center expansion identifies exactly one palindromic substring occurrence. Count both odd and even centers.

```java
int countSubstrings(String s) {
  int count = 0;
  for (int c = 0; c < 2 * s.length() - 1; c++) {
    int l = c / 2, r = l + c % 2;
    while (l >= 0 && r < s.length() && s.charAt(l--) == s.charAt(r++)) count++;
  }
  return count;
}
```

**Dry run.** aaa: singletons3, pairs2, triple1 →6.

**Time and space complexity.** O(n²) time; O(1) space.

**Follow-up.** How does counting occurrences differ from counting distinct palindromes?

## 181. Decode Ways

**Medium** · [Problem](https://leetcode.com/problems/decode-ways/) · [Compilable Java](java/P181.java)

**Approach and explanation.** A nonzero trailing digit can stand alone; a trailing pair from10 to26 can form one letter. Sum these two ways from earlier prefix states.

```java
int numDecodings(String s) {
  int prev = 1, cur = s.charAt(0) == '0' ? 0 : 1;
  for (int i = 1; i < s.length(); i++) {
    int next = s.charAt(i) == '0' ? 0 : cur;
    int pair = (s.charAt(i - 1) - '0') * 10 + s.charAt(i) - '0';
    if (pair >= 10 && pair <= 26) next += prev;
    prev = cur;
    cur = next;
  }
  return cur;
}
```

**Dry run.** 226: dp1=1;22 gives2;26 adds dp1 to dp2 →3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why is 06 not a valid pair?

## 182. Coin Change

**Medium** · [Problem](https://leetcode.com/problems/coin-change/) · [Compilable Java](java/P182.java)

**Approach and explanation.** dp[v] is the fewest coins totaling v. Try each possible final coin; initialize unreachable values above any valid answer.

```java
int coinChange(int[] coins, int amount) {
  int[] dp = new int[amount + 1];
  Arrays.fill(dp, amount + 1);
  dp[0] = 0;
  for (int v = 1; v <= amount; v++)
    for (int c : coins) if (c <= v) dp[v] = Math.min(dp[v], dp[v - c] + 1);
  return dp[amount] > amount ? -1 : dp[amount];
}
```

**Dry run.** coins[1,3,4],amount6: dp3=1,dp4=1,dp6=min(dp5+1,dp3+1,dp2+1)=2.

**Time and space complexity.** O(amount·coinCount) time; O(amount) space.

**Follow-up.** Why can greedy largest-coin-first fail?

## 183. Maximum Product Subarray

**Medium** · [Problem](https://leetcode.com/problems/maximum-product-subarray/) · [Compilable Java](java/P183.java)

**Approach and explanation.** Track both largest and smallest products ending here, since multiplication by a negative swaps their roles. A fresh subarray can start at the current value.

```java
int maxProduct(int[] a) {
  int high = a[0], low = a[0], best = a[0];
  for (int i = 1; i < a.length; i++) {
    int x = a[i], h = high, l = low;
    high = Math.max(x, Math.max(x * h, x * l));
    low = Math.min(x, Math.min(x * h, x * l));
    best = Math.max(best, high);
  }
  return best;
}
```

**Dry run.** [2,3,-2,4]: max-ending2,6,-2,4; min-ending2,3,-12,-48 →global6.

**Time and space complexity.** O(n) time; O(1) space within stated product bounds.

**Follow-up.** How do zeros reset the candidate products?

## 184. Word Break

**Medium** · [Problem](https://leetcode.com/problems/word-break/) · [Compilable Java](java/P184.java)

**Approach and explanation.** dp[i] means prefix s[0..i) is segmentable. Try every earlier segment boundary whose prefix is already feasible.

```java
boolean wordBreak(String s, List<String> wordDict) {
  Set<String> dict = new HashSet<>(wordDict);
  boolean[] dp = new boolean[s.length() + 1];
  dp[0] = true;
  for (int i = 1; i <= s.length(); i++)
    for (int j = 0; j < i; j++)
      if (dp[j] && dict.contains(s.substring(j, i))) {
        dp[i] = true;
        break;
      }
  return dp[s.length()];
}
```

**Dry run.** leetcode with leet,code: dp4 true from0; dp8 true from4 →true.

**Time and space complexity.** O(n³+D) time including substring copying; O(n+D) space, D dictionary characters.

**Follow-up.** How can a trie avoid testing all substrings?

## 185. Longest Increasing Subsequence

**Medium** · [Problem](https://leetcode.com/problems/longest-increasing-subsequence/) · [Compilable Java](java/P185.java)

**Approach and explanation.** tails[len−1] is the smallest possible ending value of an increasing subsequence of length len. Replace the first tail at least x; append if none exists.

```java
int lengthOfLIS(int[] a) {
  int[] tails = new int[a.length];
  int size = 0;
  for (int x : a) {
    int l = 0, r = size;
    while (l < r) {
      int m = (l + r) / 2;
      if (tails[m] < x) l = m + 1;
      else r = m;
    }
    tails[l] = x;
    if (l == size) size++;
  }
  return size;
}
```

**Dry run.** [10,9,2,5,3,7]: tails[10]→[9]→[2]→[2,5]→[2,3]→[2,3,7]; length3.

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** How would predecessor indices reconstruct one LIS?

## 186. Partition Equal Subset Sum

**Medium** · [Problem](https://leetcode.com/problems/partition-equal-subset-sum/) · [Compilable Java](java/P186.java)

**Approach and explanation.** Equal partition exists exactly when a subset totals half the overall sum. Update achievable sums descending so each number is used once.

```java
boolean canPartition(int[] a) {
  int sum = Arrays.stream(a).sum();
  if (sum % 2 != 0) return false;
  int target = sum / 2;
  boolean[] dp = new boolean[target + 1];
  dp[0] = true;
  for (int x : a) for (int s = target; s >= x; s--) dp[s] |= dp[s - x];
  return dp[target];
}
```

**Dry run.** [1,5,11,5],total22: sum11 reachable by11 or1+5+5 →true.

**Time and space complexity.** O(nS) time; O(S) space, S half the total.

**Follow-up.** Why would ascending updates accidentally allow reuse?

## 187. Combination Sum IV

**Medium** · [Problem](https://leetcode.com/problems/combination-sum-iv/) · [Compilable Java](java/P187.java)

**Approach and explanation.** For each target sum, choose the last number and add the number of sequences forming the remainder. Sum-first loop order counts different orders separately.

```java
int combinationSum4(int[] nums, int target) {
  int[] dp = new int[target + 1];
  dp[0] = 1;
  for (int s = 1; s <= target; s++) for (int x : nums) if (x <= s) dp[s] += dp[s - x];
  return dp[target];
}
```

**Dry run.** [1,2],target3: dp0=1,dp1=1,dp2=2,dp3=3 →111,12,21.

**Time and space complexity.** O(target·n) time; O(target) space.

**Follow-up.** Why would allowing negative numbers require a length bound?

## 188. Perfect Squares

**Medium** · [Problem](https://leetcode.com/problems/perfect-squares/) · [Compilable Java](java/P188.java)

**Approach and explanation.** Treat each square as a reusable coin. dp[i] is one plus the smallest dp[i−j²] over squares not exceeding i.

```java
int numSquares(int n) {
  int[] dp = new int[n + 1];
  for (int i = 1; i <= n; i++) {
    dp[i] = i;
    for (int j = 1; j <= i / j; j++) dp[i] = Math.min(dp[i], 1 + dp[i - j * j]);
  }
  return dp[n];
}
```

**Dry run.** n12: dp4=1,dp8=2,dp12=3 via4+4+4.

**Time and space complexity.** O(n√n) time; O(n) space.

**Follow-up.** Which number-theoretic theorems bound the answer by four?

## 189. Integer Break

**Medium** · [Problem](https://leetcode.com/problems/integer-break/) · [Compilable Java](java/P189.java)

**Approach and explanation.** Force a first split j+(i−j). Either leave the remainder intact or use its best already-broken product.

```java
int integerBreak(int n) {
  int[] dp = new int[n + 1];
  for (int i = 2; i <= n; i++)
    for (int j = 1; j < i; j++) dp[i] = Math.max(dp[i], j * Math.max(i - j, dp[i - j]));
  return dp[n];
}
```

**Dry run.** n4: split1+3 gives3; split2+2 gives4 →4.

**Time and space complexity.** O(n²) time; O(n) space.

**Follow-up.** Why does maximizing factors of three give a greedy solution?

## 190. Stone Game III

**Hard** · [Problem](https://leetcode.com/problems/stone-game-iii/) · [Compilable Java](java/P190.java)

**Approach and explanation.** dp[i] is the best score difference the current player can force from suffix i. Taking one to three stones earns their sum minus the opponent’s best difference.

```java
String stoneGameIII(int[] a) {
  int n = a.length;
  int[] dp = new int[n + 1];
  for (int i = n - 1; i >= 0; i--) {
    dp[i] = Integer.MIN_VALUE;
    int sum = 0;
    for (int k = 0; k < 3 && i + k < n; k++) {
      sum += a[i + k];
      dp[i] = Math.max(dp[i], sum - dp[i + k + 1]);
    }
  }
  return dp[0] > 0 ? "Alice" : dp[0] < 0 ? "Bob" : "Tie";
}
```

**Dry run.** [1,2,3,7]: first player’s best difference−1 →Bob.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How could only the next three states be retained?
