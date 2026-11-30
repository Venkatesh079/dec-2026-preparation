# Two Pointers

[Back to index](README.md)

## 023. Reverse String

**Easy** · [Problem](https://leetcode.com/problems/reverse-string/) · [Compilable Java](java/P023.java)

**Approach and explanation.** Swap symmetric characters while the endpoints have not crossed.

```java
void reverseString(char[] s) {
  for (int l = 0, r = s.length - 1; l < r; l++, r--) {
    char t = s[l];
    s[l] = s[r];
    s[r] = t;
  }
}
```

**Dry run.** abcd → dbca → dcba.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** What changes for UTF-16 surrogate pairs?

## 024. Valid Palindrome

**Easy** · [Problem](https://leetcode.com/problems/valid-palindrome/) · [Compilable Java](java/P024.java)

**Approach and explanation.** Skip non-alphanumeric characters at each end, then compare case-insensitively. Assumes the problem’s ASCII input domain.

```java
boolean isPalindrome(String s) {
  int l = 0, r = s.length() - 1;
  while (l < r) {
    if (!Character.isLetterOrDigit(s.charAt(l))) {
      l++;
      continue;
    }
    if (!Character.isLetterOrDigit(s.charAt(r))) {
      r--;
      continue;
    }
    if (Character.toLowerCase(s.charAt(l++)) != Character.toLowerCase(s.charAt(r--)))
      return false;
  }
  return true;
}
```

**Dry run.** A,b,a → compare A/a, skip comma, center b → true.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How should Unicode normalization and case folding be handled?

## 025. Valid Palindrome II

**Easy** · [Problem](https://leetcode.com/problems/valid-palindrome-ii/) · [Compilable Java](java/P025.java)

**Approach and explanation.** At the first mismatch, a valid single deletion must remove either the left or right character. Test both remaining ranges.

```java
boolean validPalindrome(String s) {
  int l = 0, r = s.length() - 1;
  while (l < r) {
    if (s.charAt(l) != s.charAt(r)) return pal(s, l + 1, r) || pal(s, l, r - 1);
    l++;
    r--;
  }
  return true;
}

boolean pal(String s, int l, int r) {
  while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
  return true;
}
```

**Dry run.** abca: a/a match; b/c mismatch; deleting b leaves aca → true.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you allow up to k deletions?

## 026. Merge Strings Alternately

**Easy** · [Problem](https://leetcode.com/problems/merge-strings-alternately/) · [Compilable Java](java/P026.java)

**Approach and explanation.** At each index append the available character from each string, in order.

```java
String mergeAlternately(String a, String b) {
  StringBuilder s = new StringBuilder();
  for (int i = 0; i < Math.max(a.length(), b.length()); i++) {
    if (i < a.length()) s.append(a.charAt(i));
    if (i < b.length()) s.append(b.charAt(i));
  }
  return s.toString();
}
```

**Dry run.** ab/pqrs → ap → apbq → apbqr → apbqrs.

**Time and space complexity.** O(n+m) time and output space.

**Follow-up.** How would you alternate more than two streams?

## 027. Merge Sorted Array

**Easy** · [Problem](https://leetcode.com/problems/merge-sorted-array/) · [Compilable Java](java/P027.java)

**Approach and explanation.** Fill the destination from the back so unread values in its first m positions cannot be overwritten.

```java
void merge(int[] a, int m, int[] b, int n) {
  int i = m - 1, j = n - 1, k = m + n - 1;
  while (j >= 0) a[k--] = (i >= 0 && a[i] > b[j]) ? a[i--] : b[j--];
}
```

**Dry run.** [1,3,0,0], [2,4]: write 4,3,2 → [1,2,3,4].

**Time and space complexity.** O(m+n) time; O(1) space.

**Follow-up.** Why is merging from the front unsafe without a buffer?

## 028. Remove Duplicates From Sorted Array

**Easy** · [Problem](https://leetcode.com/problems/remove-duplicates-from-sorted-array/) · [Compilable Java](java/P028.java)

**Approach and explanation.** In sorted input, a value is new exactly when it differs from the last retained value.

```java
int removeDuplicates(int[] a) {
  int w = 0;
  for (int x : a) if (w == 0 || a[w - 1] != x) a[w++] = x;
  return w;
}
```

**Dry run.** [1,1,2,2,3] → retained prefix [1,2,3], k=3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you retain at most two copies?

## 029. Two Sum II Input Array Is Sorted

**Medium** · [Problem](https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/) · [Compilable Java](java/P029.java)

**Approach and explanation.** A sum that is too small requires increasing the left value; a sum that is too large requires decreasing the right value. Sorted order justifies both eliminations.

```java
int[] twoSum(int[] a, int target) {
  int l = 0, r = a.length - 1;
  while (l < r) {
    long sum = (long) a[l] + a[r];
    if (sum == target) return new int[] {l + 1, r + 1};
    if (sum < target) l++;
    else r--;
  }
  return new int[0];
}
```

**Dry run.** [2,7,11,15], target 9: 17 too large → 13 too large → 9 → [1,2].

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would duplicates affect counting all pairs?

## 030. 3Sum

**Medium** · [Problem](https://leetcode.com/problems/3sum/) · [Compilable Java](java/P030.java)

**Approach and explanation.** Sort, fix one value, and solve the remaining two-sum range with two pointers. Skip equal fixed values and equal endpoints after a match.

```java
List<List<Integer>> threeSum(int[] a) {
  Arrays.sort(a);
  List<List<Integer>> out = new ArrayList<>();
  for (int i = 0; i < a.length - 2; i++) {
    if (i > 0 && a[i] == a[i - 1]) continue;
    int l = i + 1, r = a.length - 1;
    while (l < r) {
      long sum = (long) a[i] + a[l] + a[r];
      if (sum < 0) l++;
      else if (sum > 0) r--;
      else {
        out.add(List.of(a[i], a[l], a[r]));
        int x = a[l], y = a[r];
        while (l < r && a[l] == x) l++;
        while (l < r && a[r] == y) r--;
      }
    }
  }
  return out;
}
```

**Dry run.** [-1,0,1,2,-1,-4] → sorted [-4,-1,-1,0,1,2]; fixed -1 yields [-1,-1,2] and [-1,0,1].

**Time and space complexity.** O(n²) time; sorting stack O(log n), excluding output.

**Follow-up.** Can you return original indices while preserving the input?

## 031. 4Sum

**Medium** · [Problem](https://leetcode.com/problems/4sum/) · [Compilable Java](java/P031.java)

**Approach and explanation.** Sort and fix two values, then use two pointers for the remaining sum. Use long for the four-value sum to avoid overflow.

```java
List<List<Integer>> fourSum(int[] a, int target) {
  Arrays.sort(a);
  List<List<Integer>> out = new ArrayList<>();
  int n = a.length;
  for (int i = 0; i < n - 3; i++) {
    if (i > 0 && a[i] == a[i - 1]) continue;
    for (int j = i + 1; j < n - 2; j++) {
      if (j > i + 1 && a[j] == a[j - 1]) continue;
      int l = j + 1, r = n - 1;
      while (l < r) {
        long s = (long) a[i] + a[j] + a[l] + a[r];
        if (s < target) l++;
        else if (s > target) r--;
        else {
          out.add(List.of(a[i], a[j], a[l], a[r]));
          int x = a[l], y = a[r];
          while (l < r && a[l] == x) l++;
          while (l < r && a[r] == y) r--;
        }
      }
    }
  }
  return out;
}
```

**Dry run.** [2,2,2,2,2], target 8: the first pair finds [2,2,2,2]; duplicate skips prevent repeats.

**Time and space complexity.** O(n³) time; O(log n) sorting stack excluding output.

**Follow-up.** How would a reusable k-sum recursion work?

## 032. Rotate Array

**Medium** · [Problem](https://leetcode.com/problems/rotate-array/) · [Compilable Java](java/P032.java)

**Approach and explanation.** Reverse the whole array, then reverse the first k and remaining n−k elements. This preserves each block’s internal order after relocating it.

```java
void rotate(int[] a, int k) {
  if (a.length == 0) return;
  k %= a.length;
  rev(a, 0, a.length - 1);
  rev(a, 0, k - 1);
  rev(a, k, a.length - 1);
}

void rev(int[] a, int l, int r) {
  while (l < r) {
    int t = a[l];
    a[l++] = a[r];
    a[r--] = t;
  }
}
```

**Dry run.** [1,2,3,4,5], k=2 → [5,4,3,2,1] → [4,5,3,2,1] → [4,5,1,2,3].

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Can cycle replacement rotate each element with one write?

## 033. Container With Most Water

**Medium** · [Problem](https://leetcode.com/problems/container-with-most-water/) · [Compilable Java](java/P033.java)

**Approach and explanation.** Evaluate the current endpoints and move the shorter wall. Keeping it while shrinking width cannot improve the area.

```java
int maxArea(int[] h) {
  int l = 0, r = h.length - 1, best = 0;
  while (l < r) {
    best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
    if (h[l] < h[r]) l++;
    else r--;
  }
  return best;
}
```

**Dry run.** [1,8,6,2,5,4,8,3,7]: first area 8; move left to height 8, area 7×7=49.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why does moving the taller wall lack the same elimination proof?

## 034. Boats to Save People

**Medium** · [Problem](https://leetcode.com/problems/boats-to-save-people/) · [Compilable Java](java/P034.java)

**Approach and explanation.** Sort weights. Always assign the heaviest remaining person; pair with the lightest only when both fit. If they do not fit, no partner can fit with the heaviest.

```java
int numRescueBoats(int[] p, int limit) {
  Arrays.sort(p);
  int l = 0, r = p.length - 1, boats = 0;
  while (l <= r) {
    if (p[l] + p[r] <= limit) l++;
    r--;
    boats++;
  }
  return boats;
}
```

**Dry run.** [1,2,2,3], limit 3: 3 alone; 1+2 together; 2 alone → 3 boats.

**Time and space complexity.** O(n log n) time; O(log n) sorting stack.

**Follow-up.** Why does this greedy argument depend on at most two people per boat?

## 035. Trapping Rain Water

**Hard** · [Problem](https://leetcode.com/problems/trapping-rain-water/) · [Compilable Java](java/P035.java)

**Approach and explanation.** Track maximum walls seen from both sides. Process the side with the smaller maximum because the opposite side already supplies a sufficient boundary.

```java
int trap(int[] h) {
  int l = 0, r = h.length - 1, lm = 0, rm = 0, water = 0;
  while (l <= r) {
    lm = Math.max(lm, h[l]);
    rm = Math.max(rm, h[r]);
    if (lm <= rm) water += lm - h[l++];
    else water += rm - h[r--];
  }
  return water;
}
```

**Dry run.** [2,0,2]: left max 2, right max 2; center traps 2 → total 2.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How does a monotonic stack identify bounded basins?
