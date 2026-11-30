# Sliding Window

[Back to index](README.md)

## 036. Contains Duplicate II

**Easy** · [Problem](https://leetcode.com/problems/contains-duplicate-ii/) · [Compilable Java](java/P036.java)

**Approach and explanation.** Remember the latest index of each value. It gives the smallest possible distance to the current equal value.

```java
boolean containsNearbyDuplicate(int[] a, int k) {
  Map<Integer, Integer> last = new HashMap<>();
  for (int i = 0; i < a.length; i++) {
    Integer prev = last.put(a[i], i);
    if (prev != null && i - prev <= k) return true;
  }
  return false;
}
```

**Dry run.** [1,2,1], k=2: previous 1 at 0, current at 2 → distance 2 → true.

**Time and space complexity.** Expected O(n) time; O(n) space.

**Follow-up.** Can a set restricted to the last k positions reduce memory?

## 037. Best Time to Buy And Sell Stock

**Easy** · [Problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/) · [Compilable Java](java/P037.java)

**Approach and explanation.** Track the cheapest earlier price and the best profit from selling today.

```java
int maxProfit(int[] prices) {
  int low = Integer.MAX_VALUE, best = 0;
  for (int p : prices) {
    low = Math.min(low, p);
    best = Math.max(best, p - low);
  }
  return best;
}
```

**Dry run.** [7,1,5,3,6,4]: minimum becomes 1; profits 4 then 5 → answer 5.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you return buy and sell indices?

## 038. Longest Substring Without Repeating Characters

**Medium** · [Problem](https://leetcode.com/problems/longest-substring-without-repeating-characters/) · [Compilable Java](java/P038.java)

**Approach and explanation.** Keep a window without duplicate UTF-16 characters. Move its left edge beyond the previous occurrence, never backward.

```java
int lengthOfLongestSubstring(String s) {
  Map<Character, Integer> last = new HashMap<>();
  int l = 0, best = 0;
  for (int r = 0; r < s.length(); r++) {
    Integer p = last.put(s.charAt(r), r);
    if (p != null) l = Math.max(l, p + 1);
    best = Math.max(best, r - l + 1);
  }
  return best;
}
```

**Dry run.** abba: windows a,ab,b,ba → longest length 2.

**Time and space complexity.** Expected O(n) time; O(min(n,alphabet size)) space.

**Follow-up.** How would the length be measured in Unicode code points?

## 039. Longest Repeating Character Replacement

**Medium** · [Problem](https://leetcode.com/problems/longest-repeating-character-replacement/) · [Compilable Java](java/P039.java)

**Approach and explanation.** For uppercase letters, a window needs length−largestFrequency replacements. Recompute the maximum after shrinking to keep the invariant explicit.

```java
int characterReplacement(String s, int k) {
  int[] f = new int[26];
  int l = 0, best = 0;
  for (int r = 0; r < s.length(); r++) {
    f[s.charAt(r) - 'A']++;
    while (r - l + 1 - Arrays.stream(f).max().orElse(0) > k) f[s.charAt(l++) - 'A']--;
    best = Math.max(best, r - l + 1);
  }
  return best;
}
```

**Dry run.** AABABBA, k=1: AABA has length 4 and three As, requiring one replacement; no length-5 window qualifies.

**Time and space complexity.** O(26n)=O(n) time; O(1) space.

**Follow-up.** Why can the historical maximum frequency also be used without recomputing?

## 040. Permutation In String

**Medium** · [Problem](https://leetcode.com/problems/permutation-in-string/) · [Compilable Java](java/P040.java)

**Approach and explanation.** A permutation has exactly the same letter counts. Compare a fixed-length window with the pattern counts. Assumes lowercase English letters.

```java
boolean checkInclusion(String p, String s) {
  int m = p.length();
  if (m > s.length()) return false;
  int[] a = new int[26], b = new int[26];
  for (char c : p.toCharArray()) a[c - 'a']++;
  for (int i = 0; i < s.length(); i++) {
    b[s.charAt(i) - 'a']++;
    if (i >= m) b[s.charAt(i - m) - 'a']--;
    if (i >= m - 1 && Arrays.equals(a, b)) return true;
  }
  return false;
}
```

**Dry run.** ab in eidbaooo: windows ei,id,db,ba; ba matches counts a=1,b=1 → true.

**Time and space complexity.** O(26n+m)=O(n+m) time; O(1) space.

**Follow-up.** How can a mismatch counter avoid comparing all 26 counts?

## 041. Minimum Size Subarray Sum

**Medium** · [Problem](https://leetcode.com/problems/minimum-size-subarray-sum/) · [Compilable Java](java/P041.java)

**Approach and explanation.** Because all input values are positive, extending increases the sum and shrinking decreases it. Shrink every qualifying window to find the shortest.

```java
int minSubArrayLen(int target, int[] a) {
  int l = 0, best = a.length + 1;
  long sum = 0;
  for (int r = 0; r < a.length; r++) {
    sum += a[r];
    while (sum >= target) {
      best = Math.min(best, r - l + 1);
      sum -= a[l++];
    }
  }
  return best > a.length ? 0 : best;
}
```

**Dry run.** target 7, [2,3,1,2,4,3]: qualifying windows shrink down to [4,3] → 2.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Which prefix-sum/deque technique supports negative elements?

## 042. Find K Closest Elements

**Medium** · [Problem](https://leetcode.com/problems/find-k-closest-elements/) · [Compilable Java](java/P042.java)

**Approach and explanation.** The answer is a contiguous length-k block in sorted input. Binary-search its left boundary by comparing which endpoint would be worse. Ties retain the left block.

```java
List<Integer> findClosestElements(int[] a, int k, int x) {
  int l = 0, r = a.length - k;
  while (l < r) {
    int m = (l + r) >>> 1;
    if ((long) x - a[m] > (long) a[m + k] - x) l = m + 1;
    else r = m;
  }
  List<Integer> out = new ArrayList<>();
  for (int i = l; i < l + k; i++) out.add(a[i]);
  return out;
}
```

**Dry run.** [1,2,3,4,5], k=4,x=3: compare distance to 1 and 5; tie chooses start 0 → [1,2,3,4].

**Time and space complexity.** O(log(n−k+1)+k) time; O(k) output space.

**Follow-up.** How would unsorted input change the approach?

## 043. Minimum Window Substring

**Hard** · [Problem](https://leetcode.com/problems/minimum-window-substring/) · [Compilable Java](java/P043.java)

**Approach and explanation.** Expand until every required occurrence is covered, then shrink while coverage remains valid. A deficit array handles duplicate required characters. Assumes ASCII input.

```java
String minWindow(String s, String t) {
  if (t.isEmpty()) return "";
  int[] need = new int[128];
  for (char c : t.toCharArray()) need[c]++;
  int missing = t.length(), l = 0, start = 0, best = Integer.MAX_VALUE;
  for (int r = 0; r < s.length(); r++) {
    if (need[s.charAt(r)]-- > 0) missing--;
    while (missing == 0) {
      if (r - l + 1 < best) {
        best = r - l + 1;
        start = l;
      }
      if (++need[s.charAt(l++)] > 0) missing++;
    }
  }
  return best == Integer.MAX_VALUE ? "" : s.substring(start, start + best);
}
```

**Dry run.** ADOBECODEBANC, ABC: first cover ADOBEC; later shrink through BANC → minimum BANC.

**Time and space complexity.** O(n+m) time; O(1) auxiliary space for ASCII.

**Follow-up.** How would you handle a large Unicode alphabet?

## 044. Sliding Window Maximum

**Hard** · [Problem](https://leetcode.com/problems/sliding-window-maximum/) · [Compilable Java](java/P044.java)

**Approach and explanation.** Keep indices in decreasing value order. Remove expired indices from the front and dominated values from the back; the front always identifies the maximum.

```java
int[] maxSlidingWindow(int[] a, int k) {
  Deque<Integer> q = new ArrayDeque<>();
  int[] out = new int[a.length - k + 1];
  for (int i = 0; i < a.length; i++) {
    while (!q.isEmpty() && q.peekFirst() <= i - k) q.removeFirst();
    while (!q.isEmpty() && a[q.peekLast()] <= a[i]) q.removeLast();
    q.addLast(i);
    if (i >= k - 1) out[i - k + 1] = a[q.peekFirst()];
  }
  return out;
}
```

**Dry run.** [1,3,-1,-3,5], k=3: deque maxima for windows are 3,3,5; inserting 5 removes all smaller candidates.

**Time and space complexity.** O(n) time; O(k) auxiliary space plus O(n−k+1) output.

**Follow-up.** How would you compute both window minima and maxima?
