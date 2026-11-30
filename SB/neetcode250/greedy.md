# Greedy

[Back to index](README.md)

## 207. Lemonade Change

**Easy** · [Problem](https://leetcode.com/problems/lemonade-change/) · [Compilable Java](java/P207.java)

**Approach and explanation.** Keep counts of fives and tens. For twenty-dollar payments prefer ten+five over three fives, preserving flexible five-dollar bills.

```java
boolean lemonadeChange(int[] bills) {
  int five = 0, ten = 0;
  for (int b : bills) {
    if (b == 5) five++;
    else if (b == 10) {
      if (five == 0) return false;
      five--;
      ten++;
    } else if (ten > 0 && five > 0) {
      ten--;
      five--;
    } else if (five >= 3) five -= 3;
    else return false;
  }
  return true;
}
```

**Dry run.** [5,5,5,10,20]: fives3→2 after10; use10+5 for20 →true.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why is a ten less useful than two fives?

## 208. Maximum Subarray

**Medium** · [Problem](https://leetcode.com/problems/maximum-subarray/) · [Compilable Java](java/P208.java)

**Approach and explanation.** Kadane’s recurrence either extends the previous best ending here or starts a new subarray at the current value. Initialize from an actual element for all-negative input.

```java
int maxSubArray(int[] a) {
  int cur = a[0], best = cur;
  for (int i = 1; i < a.length; i++) {
    cur = Math.max(a[i], cur + a[i]);
    best = Math.max(best, cur);
  }
  return best;
}
```

**Dry run.** [-2,1,-3,4,-1,2,1]: ending sums−2,1,−2,4,3,5,6 →best6.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you return the winning interval?

## 209. Maximum Sum Circular Subarray

**Medium** · [Problem](https://leetcode.com/problems/maximum-sum-circular-subarray/) · [Compilable Java](java/P209.java)

**Approach and explanation.** A wrapping maximum equals total sum minus a minimum nonwrapping subarray. Compare this with ordinary Kadane; if all values are negative, return the ordinary maximum to avoid choosing an empty complement.

```java
int maxSubarraySumCircular(int[] a) {
  int hi = a[0], lo = a[0], best = a[0], worst = a[0], sum = a[0];
  for (int i = 1; i < a.length; i++) {
    hi = Math.max(a[i], hi + a[i]);
    lo = Math.min(a[i], lo + a[i]);
    best = Math.max(best, hi);
    worst = Math.min(worst, lo);
    sum += a[i];
  }
  return best < 0 ? best : Math.max(best, sum - worst);
}
```

**Dry run.** [5,-3,5]: total7,min−3 →wrap10,ordinary7 →10.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why does the all-negative special case matter?

## 210. Longest Turbulent Subarray

**Medium** · [Problem](https://leetcode.com/problems/longest-turbulent-subarray/) · [Compilable Java](java/P210.java)

**Approach and explanation.** Track alternating runs ending with an up or down comparison. Equality resets both; a new up run extends only the previous down run and vice versa.

```java
int maxTurbulenceSize(int[] a) {
  int up = 1, down = 1, best = 1;
  for (int i = 1; i < a.length; i++) {
    if (a[i] > a[i - 1]) {
      up = down + 1;
      down = 1;
    } else if (a[i] < a[i - 1]) {
      down = up + 1;
      up = 1;
    } else up = down = 1;
    best = Math.max(best, Math.max(up, down));
  }
  return best;
}
```

**Dry run.** [9,4,2,10,7,8]: suffix4,2,10,7,8 alternates down,up,down,up →length5.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you identify the longest interval’s boundaries?

## 211. Jump Game

**Medium** · [Problem](https://leetcode.com/problems/jump-game/) · [Compilable Java](java/P211.java)

**Approach and explanation.** Maintain the farthest reachable index. If the scan reaches an index beyond that boundary, no earlier position can bridge the gap.

```java
boolean canJump(int[] a) {
  int reach = 0;
  for (int i = 0; i < a.length; i++) {
    if (i > reach) return false;
    reach = Math.max(reach, i + a[i]);
  }
  return true;
}
```

**Dry run.** [2,3,1,1,4]: reach2 after0; reach4 after1 →true.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you return a valid jump path?

## 212. Jump Game II

**Medium** · [Problem](https://leetcode.com/problems/jump-game-ii/) · [Compilable Java](java/P212.java)

**Approach and explanation.** Treat reachable positions as BFS layers. Scan the current layer to compute the farthest endpoint of the next layer; crossing a layer boundary requires one jump. Input guarantees reachability.

```java
int jump(int[] a) {
  int end = 0, far = 0, jumps = 0;
  for (int i = 0; i < a.length - 1; i++) {
    far = Math.max(far, i + a[i]);
    if (i == end) {
      jumps++;
      end = far;
    }
  }
  return jumps;
}
```

**Dry run.** [2,3,1,1,4]: layer0 ends0, next2 →jump1; positions1..2 extend to4 →jump2.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you detect an unreachable destination?

## 213. Jump Game VII

**Medium** · [Problem](https://leetcode.com/problems/jump-game-vii/) · [Compilable Java](java/P213.java)

**Approach and explanation.** Maintain a count of reachable indices in the predecessor window [i−maxJump,i−minJump]. Position i is reachable exactly when it is zero and the count is positive.

```java
boolean canReach(String s, int minJump, int maxJump) {
  boolean[] dp = new boolean[s.length()];
  dp[0] = s.charAt(0) == '0';
  int count = 0;
  for (int i = 1; i < s.length(); i++) {
    if (i >= minJump && dp[i - minJump]) count++;
    if (i > maxJump && dp[i - maxJump - 1]) count--;
    dp[i] = s.charAt(i) == '0' && count > 0;
  }
  return dp[s.length() - 1];
}
```

**Dry run.** 011010,min2,max3: index3 reachable from0; index5 reachable from3 →true.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** Can a queue retain only reachable positions?

## 214. Gas Station

**Medium** · [Problem](https://leetcode.com/problems/gas-station/) · [Compilable Java](java/P214.java)

**Approach and explanation.** If a candidate route’s running fuel becomes negative, every start within that failed segment is impossible. Restart after it. A nonnegative total balance guarantees the final candidate works.

```java
int canCompleteCircuit(int[] gas, int[] cost) {
  int total = 0, tank = 0, start = 0;
  for (int i = 0; i < gas.length; i++) {
    int d = gas[i] - cost[i];
    total += d;
    tank += d;
    if (tank < 0) {
      start = i + 1;
      tank = 0;
    }
  }
  return total < 0 ? -1 : start;
}
```

**Dry run.** gas[1,2,3,4,5],cost[3,4,5,1,2]: fail through index2; restart3; total0 →3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why can none of the skipped starts finish the failed segment?

## 215. Hand of Straights

**Medium** · [Problem](https://leetcode.com/problems/hand-of-straights/) · [Compilable Java](java/P215.java)

**Approach and explanation.** The smallest remaining card must start a consecutive group. Remove one copy of each required successor; any missing value makes grouping impossible.

```java
boolean isNStraightHand(int[] hand, int groupSize) {
  if (hand.length % groupSize != 0) return false;
  TreeMap<Integer, Integer> f = new TreeMap<>();
  for (int x : hand) f.merge(x, 1, Integer::sum);
  while (!f.isEmpty()) {
    int start = f.firstKey();
    for (int j = 0; j < groupSize; j++) {
      int x = start + j, count = f.getOrDefault(x, 0);
      if (count == 0) return false;
      if (count == 1) f.remove(x);
      else f.put(x, count - 1);
    }
  }
  return true;
}
```

**Dry run.** [1,2,3,6,2,3,4,7,8],group3: remove123,234,678 →true.

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** How would you batch-remove the full frequency of the smallest card?

## 216. Dota2 Senate

**Medium** · [Problem](https://leetcode.com/problems/dota2-senate/) · [Compilable Java](java/P216.java)

**Approach and explanation.** Queue the upcoming turn indices of both parties. The earlier senator bans the other and returns with its index shifted by n; stop when one queue is empty.

```java
String predictPartyVictory(String senate) {
  Queue<Integer> r = new ArrayDeque<>(), d = new ArrayDeque<>();
  int n = senate.length();
  for (int i = 0; i < n; i++)
    if (senate.charAt(i) == 'R') r.add(i);
    else d.add(i);
  while (!r.isEmpty() && !d.isEmpty()) {
    int a = r.remove(), b = d.remove();
    if (a < b) r.add(a + n);
    else d.add(b + n);
  }
  return r.isEmpty() ? "Dire" : "Radiant";
}
```

**Dry run.** RDD: R0 bans D1,returns3; D2 bans R3 →Dire.

**Time and space complexity.** O(n) time and space because each contest removes one senator.

**Follow-up.** Why can each senator greedily ban the earliest opposing senator?

## 217. Merge Triplets to Form Target Triplet

**Medium** · [Problem](https://leetcode.com/problems/merge-triplets-to-form-target-triplet/) · [Compilable Java](java/P217.java)

**Approach and explanation.** Discard triplets exceeding target in any coordinate, since maxima can never undo an excess. Merge the remaining coordinatewise maxima and compare with target.

```java
boolean mergeTriplets(int[][] triplets, int[] target) {
  int[] best = new int[3];
  for (int[] t : triplets)
    if (t[0] <= target[0] && t[1] <= target[1] && t[2] <= target[2])
      for (int i = 0; i < 3; i++) best[i] = Math.max(best[i], t[i]);
  return Arrays.equals(best, target);
}
```

**Dry run.** target[2,7,5],safe[2,3,4] and[1,7,5] merge to target →true.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How does the proof generalize to d dimensions?

## 218. Partition Labels

**Medium** · [Problem](https://leetcode.com/problems/partition-labels/) · [Compilable Java](java/P218.java)

**Approach and explanation.** A partition must extend through the last occurrence of every character it contains. Close it at the earliest index equal to that furthest required endpoint.

```java
List<Integer> partitionLabels(String s) {
  int[] last = new int[26];
  for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
  List<Integer> out = new ArrayList<>();
  int start = 0, end = 0;
  for (int i = 0; i < s.length(); i++) {
    end = Math.max(end, last[s.charAt(i) - 'a']);
    if (i == end) {
      out.add(i - start + 1);
      start = i + 1;
    }
  }
  return out;
}
```

**Dry run.** abac: a ends2,b ends1 →close aba at2; c closes at3 →[3,1].

**Time and space complexity.** O(n) time; O(1) space for lowercase alphabet.

**Follow-up.** Why does earliest valid closure maximize partition count?

## 219. Valid Parenthesis String

**Medium** · [Problem](https://leetcode.com/problems/valid-parenthesis-string/) · [Compilable Java](java/P219.java)

**Approach and explanation.** Track the minimum and maximum possible unmatched opening counts. A star may decrease, preserve, or increase the count. Clamp the minimum to zero; a negative maximum proves failure.

```java
boolean checkValidString(String s) {
  int low = 0, high = 0;
  for (char c : s.toCharArray()) {
    if (c == '(') {
      low++;
      high++;
    } else if (c == ')') {
      low--;
      high--;
    } else {
      low--;
      high++;
    }
    if (high < 0) return false;
    low = Math.max(0, low);
  }
  return low == 0;
}
```

**Dry run.** (*): ranges[1,1]→[0,2]→[0,1]; minimum0 at end →true.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you construct a concrete assignment for each star?

## 220. Candy

**Hard** · [Problem](https://leetcode.com/problems/candy/) · [Compilable Java](java/P220.java)

**Approach and explanation.** Give everyone one candy. A left-to-right pass satisfies increasing left-neighbor constraints; a right-to-left pass raises allocations only as needed for right-neighbor constraints.

```java
int candy(int[] ratings) {
  int n = ratings.length;
  int[] c = new int[n];
  Arrays.fill(c, 1);
  for (int i = 1; i < n; i++) if (ratings[i] > ratings[i - 1]) c[i] = c[i - 1] + 1;
  for (int i = n - 2; i >= 0; i--)
    if (ratings[i] > ratings[i + 1]) c[i] = Math.max(c[i], c[i + 1] + 1);
  return Arrays.stream(c).sum();
}
```

**Dry run.** ratings[1,0,2]: first pass[1,1,2]; reverse raises first to2 →sum5.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** Can slope lengths yield constant auxiliary space?
