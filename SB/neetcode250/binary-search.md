# Binary Search

[Back to index](README.md)

## 059. Binary Search

**Easy** · [Problem](https://leetcode.com/problems/binary-search/) · [Compilable Java](java/P059.java)

**Approach and explanation.** Keep the target, if present, inside an inclusive sorted search interval and discard the impossible half after each comparison.

```java
int search(int[] a, int target) {
  int l = 0, r = a.length - 1;
  while (l <= r) {
    int m = l + (r - l) / 2;
    if (a[m] == target) return m;
    if (a[m] < target) l = m + 1;
    else r = m - 1;
  }
  return -1;
}
```

**Dry run.** [1,3,5,7], target 5: midpoint 3 → search right; midpoint 5 → index 2.

**Time and space complexity.** O(log n) time; O(1) space.

**Follow-up.** How do you find the first occurrence among duplicates?

## 060. Search Insert Position

**Easy** · [Problem](https://leetcode.com/problems/search-insert-position/) · [Compilable Java](java/P060.java)

**Approach and explanation.** Find the lower bound: the first position whose value is at least target. A half-open interval allows the answer n.

```java
int searchInsert(int[] a, int target) {
  int l = 0, r = a.length;
  while (l < r) {
    int m = l + (r - l) / 2;
    if (a[m] < target) l = m + 1;
    else r = m;
  }
  return l;
}
```

**Dry run.** [1,3,5], target 4: boundary moves past 3 and before 5 → 2.

**Time and space complexity.** O(log n) time; O(1) space.

**Follow-up.** How do lower bound and upper bound differ?

## 061. Guess Number Higher Or Lower

**Easy** · [Problem](https://leetcode.com/problems/guess-number-higher-or-lower/) · [Compilable Java](java/P061.java)

**Approach and explanation.** Use the provided guess API: negative means the hidden value is smaller, positive means larger. The midpoint formula avoids overflow.

```java
int guessNumber(int n) {
  int l = 1, r = n;
  while (l <= r) {
    int m = l + (r - l) / 2, g = guess(m);
    if (g == 0) return m;
    if (g < 0) r = m - 1;
    else l = m + 1;
  }
  return -1;
}
```

**Dry run.** n=10, hidden 6: guess5 → higher; guess8 → lower; guess6 → equal.

**Time and space complexity.** O(log n) API calls; O(1) space.

**Follow-up.** What if each API call has a monetary cost?

## 062. Sqrt(x)

**Easy** · [Problem](https://leetcode.com/problems/sqrtx/) · [Compilable Java](java/P062.java)

**Approach and explanation.** Find the largest integer whose square is at most x. Compute squares in long to prevent overflow.

```java
int mySqrt(int x) {
  int l = 0, r = x, ans = 0;
  while (l <= r) {
    int m = l + (r - l) / 2;
    if ((long) m * m <= x) {
      ans = m;
      l = m + 1;
    } else r = m - 1;
  }
  return ans;
}
```

**Dry run.** x=8: 2² fits, 3² does not → 2.

**Time and space complexity.** O(log x) time; O(1) space.

**Follow-up.** How does Newton iteration compare?

## 063. Search a 2D Matrix

**Medium** · [Problem](https://leetcode.com/problems/search-a-2d-matrix/) · [Compilable Java](java/P063.java)

**Approach and explanation.** The row-order guarantee makes the matrix a single sorted sequence. Convert a flat index to row=index/columns and column=index%columns.

```java
boolean searchMatrix(int[][] a, int target) {
  if (a.length == 0 || a[0].length == 0) return false;
  int c = a[0].length, l = 0, r = a.length * c - 1;
  while (l <= r) {
    int m = l + (r - l) / 2, v = a[m / c][m % c];
    if (v == target) return true;
    if (v < target) l = m + 1;
    else r = m - 1;
  }
  return false;
}
```

**Dry run.** [[1,3],[5,7]], target5: flat midpoint1 is3; midpoint2 is5 → true.

**Time and space complexity.** O(log(RC)) time; O(1) space.

**Follow-up.** What if rows and columns are sorted but row ranges overlap?

## 064. Koko Eating Bananas

**Medium** · [Problem](https://leetcode.com/problems/koko-eating-bananas/) · [Compilable Java](java/P064.java)

**Approach and explanation.** Feasibility is monotone in eating speed. Sum ceil(pile/speed) and binary-search the smallest feasible speed.

```java
int minEatingSpeed(int[] piles, int h) {
  int l = 1, r = Arrays.stream(piles).max().orElse(1);
  while (l < r) {
    int m = l + (r - l) / 2;
    long hours = 0;
    for (int p : piles) hours += (p + (long) m - 1) / m;
    if (hours <= h) r = m;
    else l = m + 1;
  }
  return l;
}
```

**Dry run.** [3,6,7,11], h8: speed3 needs10 hours; speed4 needs8 → minimum4.

**Time and space complexity.** O(n log M) time; O(1) space, M largest pile.

**Follow-up.** How would impossible deadlines be detected outside the stated constraints?

## 065. Capacity to Ship Packages Within D Days

**Medium** · [Problem](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/) · [Compilable Java](java/P065.java)

**Approach and explanation.** For a proposed capacity greedily load each day until the next package would overflow it. Larger capacities never require more days.

```java
int shipWithinDays(int[] weights, int days) {
  int l = 0, r = 0;
  for (int w : weights) {
    l = Math.max(l, w);
    r += w;
  }
  while (l < r) {
    int m = l + (r - l) / 2, used = 1, load = 0;
    for (int w : weights) {
      if (load + w > m) {
        used++;
        load = 0;
      }
      load += w;
    }
    if (used <= days) r = m;
    else l = m + 1;
  }
  return l;
}
```

**Dry run.** [1,2,3,4,5], D3: capacity5 gives [1,2],[3],[4],[5], four days; capacity6 gives three.

**Time and space complexity.** O(n log S) time; O(1) space, S total weight.

**Follow-up.** Why must package order be preserved?

## 066. Find Minimum In Rotated Sorted Array

**Medium** · [Problem](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/) · [Compilable Java](java/P066.java)

**Approach and explanation.** Compare midpoint to the right endpoint. If midpoint is larger, the rotation minimum lies strictly to its right; otherwise midpoint may itself be the minimum.

```java
int findMin(int[] a) {
  int l = 0, r = a.length - 1;
  while (l < r) {
    int m = l + (r - l) / 2;
    if (a[m] > a[r]) l = m + 1;
    else r = m;
  }
  return a[l];
}
```

**Dry run.** [4,5,1,2,3]: midpoint1 ≤ right3 → keep left half including1; eventually index2.

**Time and space complexity.** O(log n) time; O(1) space for distinct values.

**Follow-up.** Why do duplicates permit a linear worst case?

## 067. Search In Rotated Sorted Array

**Medium** · [Problem](https://leetcode.com/problems/search-in-rotated-sorted-array/) · [Compilable Java](java/P067.java)

**Approach and explanation.** With distinct values, at least one half is sorted. Determine whether target lies in that half’s value range and discard the other half accordingly.

```java
int search(int[] a, int target) {
  int l = 0, r = a.length - 1;
  while (l <= r) {
    int m = l + (r - l) / 2;
    if (a[m] == target) return m;
    if (a[l] <= a[m]) {
      if (a[l] <= target && target < a[m]) r = m - 1;
      else l = m + 1;
    } else {
      if (a[m] < target && target <= a[r]) l = m + 1;
      else r = m - 1;
    }
  }
  return -1;
}
```

**Dry run.** [4,5,6,7,0,1,2], target0: sorted left half excludes0; search right → index4.

**Time and space complexity.** O(log n) time; O(1) space.

**Follow-up.** What ambiguity do duplicate endpoints introduce?

## 068. Search In Rotated Sorted Array II

**Medium** · [Problem](https://leetcode.com/problems/search-in-rotated-sorted-array-ii/) · [Compilable Java](java/P068.java)

**Approach and explanation.** Use sorted-half binary search, but when both endpoints equal midpoint, remove the equal endpoints because they reveal no sorted-side information.

```java
boolean search(int[] a, int target) {
  int l = 0, r = a.length - 1;
  while (l <= r) {
    int m = l + (r - l) / 2;
    if (a[m] == target) return true;
    if (a[l] == a[m] && a[m] == a[r]) {
      l++;
      r--;
    } else if (a[l] <= a[m]) {
      if (a[l] <= target && target < a[m]) r = m - 1;
      else l = m + 1;
    } else {
      if (a[m] < target && target <= a[r]) l = m + 1;
      else r = m - 1;
    }
  }
  return false;
}
```

**Dry run.** [1,0,1,1,1], target0: trim ambiguous 1 endpoints, then search remaining interval → true.

**Time and space complexity.** O(n) worst-case time; O(1) space.

**Follow-up.** Give an input where every trim removes only two elements.

## 069. Time Based Key Value Store

**Medium** · [Problem](https://leetcode.com/problems/time-based-key-value-store/) · [Compilable Java](java/P069.java)

**Approach and explanation.** Use a sorted timestamp map per key. A floor lookup returns the most recent timestamp not exceeding the query.

```java
class TimeMap {
  Map<String, TreeMap<Integer, String>> data = new HashMap<>();

  public void set(String key, String value, int timestamp) {
    data.computeIfAbsent(key, k -> new TreeMap<>()).put(timestamp, value);
  }

  public String get(String key, int timestamp) {
    TreeMap<Integer, String> m = data.get(key);
    if (m == null) return "";
    Map.Entry<Integer, String> e = m.floorEntry(timestamp);
    return e == null ? "" : e.getValue();
  }
}
```

**Dry run.** set(k,a,1),set(k,b,4); get(k,3) uses floor1 → a; get(k,0) → empty.

**Time and space complexity.** Set/get O(log t); O(total stored entries) space.

**Follow-up.** How does guaranteed increasing insertion time enable append-only arrays?

## 070. Split Array Largest Sum

**Hard** · [Problem](https://leetcode.com/problems/split-array-largest-sum/) · [Compilable Java](java/P070.java)

**Approach and explanation.** Binary-search the maximum allowed partition sum. Greedy packing uses the fewest partitions for that limit because values are nonnegative.

```java
int splitArray(int[] a, int k) {
  int l = 0, r = 0;
  for (int x : a) {
    l = Math.max(l, x);
    r += x;
  }
  while (l < r) {
    int m = l + (r - l) / 2, parts = 1, sum = 0;
    for (int x : a) {
      if (sum + x > m) {
        parts++;
        sum = 0;
      }
      sum += x;
    }
    if (parts <= k) r = m;
    else l = m + 1;
  }
  return l;
}
```

**Dry run.** [7,2,5,10,8], k2: limit17 needs3 groups; limit18 permits [7,2,5],[10,8] → 18.

**Time and space complexity.** O(n log S) time; O(1) space, S total sum.

**Follow-up.** Why does the greedy feasibility test fail with negative numbers?

## 071. Median of Two Sorted Arrays

**Hard** · [Problem](https://leetcode.com/problems/median-of-two-sorted-arrays/) · [Compilable Java](java/P071.java)

**Approach and explanation.** Partition the shorter array so the combined left partition holds half the elements. Cross-boundary inequalities certify that all left values precede all right values.

```java
double findMedianSortedArrays(int[] a, int[] b) {
  if (a.length > b.length) return findMedianSortedArrays(b, a);
  int m = a.length, n = b.length, l = 0, r = m;
  while (l <= r) {
    int i = (l + r) / 2, j = (m + n + 1) / 2 - i;
    int al = i == 0 ? Integer.MIN_VALUE : a[i - 1], ar = i == m ? Integer.MAX_VALUE : a[i];
    int bl = j == 0 ? Integer.MIN_VALUE : b[j - 1], br = j == n ? Integer.MAX_VALUE : b[j];
    if (al <= br && bl <= ar)
      return (m + n) % 2 == 1
          ? Math.max(al, bl)
          : ((long) Math.max(al, bl) + Math.min(ar, br)) / 2.0;
    if (al > br) r = i - 1;
    else l = i + 1;
  }
  throw new IllegalArgumentException();
}
```

**Dry run.** [1,3] and [2]: partition shorter [2] after1 element, other after1 → left max2, right min3 → odd median2.

**Time and space complexity.** O(log(min(m,n)+1)) time; O(1) space.

**Follow-up.** How would you find the kth element using partitions?

## 072. Find in Mountain Array

**Hard** · [Problem](https://leetcode.com/problems/find-in-mountain-array/) · [Compilable Java](java/P072.java)

**Approach and explanation.** First locate the peak by slope. Binary-search the ascending side before the descending side to guarantee the smallest matching index. Uses the supplied MountainArray interface.

```java
int findInMountainArray(int target, MountainArray a) {
  int l = 0, r = a.length() - 1;
  while (l < r) {
    int m = (l + r) / 2;
    if (a.get(m) < a.get(m + 1)) l = m + 1;
    else r = m;
  }
  int peak = l, ans = mountSearch(a, target, 0, peak, true);
  return ans != -1 ? ans : mountSearch(a, target, peak + 1, a.length() - 1, false);
}

int mountSearch(MountainArray a, int t, int l, int r, boolean asc) {
  while (l <= r) {
    int m = (l + r) / 2, v = a.get(m);
    if (v == t) return m;
    if ((v < t) == asc) l = m + 1;
    else r = m - 1;
  }
  return -1;
}
```

**Dry run.** [1,3,5,4,2], target3: slope search finds peak index2; ascending search returns1.

**Time and space complexity.** O(log n) API calls and time; O(1) space.

**Follow-up.** How would caching reduce repeated get calls?
