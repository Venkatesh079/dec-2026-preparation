# Arrays & Hashing

[Back to index](README.md)

## 001. Concatenation of Array

**Easy** · [Problem](https://leetcode.com/problems/concatenation-of-array/) · [Compilable Java](java/P001.java)

**Approach and explanation.** Write every value into its original position and its position shifted by n.

```java
int[] getConcatenation(int[] a) {
  int n = a.length;
  int[] out = new int[2 * n];
  for (int i = 0; i < n; i++) out[i] = out[i + n] = a[i];
  return out;
}
```

**Dry run.** [1,2] → positions 0,2 get 1; positions 1,3 get 2 → [1,2,1,2].

**Time and space complexity.** O(n) time; O(1) auxiliary space, O(n) output.

**Follow-up.** How would you expose repetitions without allocating the output?

## 002. Contains Duplicate

**Easy** · [Problem](https://leetcode.com/problems/contains-duplicate/) · [Compilable Java](java/P002.java)

**Approach and explanation.** Insert into a set; a failed insertion proves that an earlier equal value exists.

```java
boolean containsDuplicate(int[] a) {
  Set<Integer> seen = new HashSet<>();
  for (int x : a) if (!seen.add(x)) return true;
  return false;
}
```

**Dry run.** [3,1,3]: {} → {3} → {3,1}; adding 3 fails → true.

**Time and space complexity.** Expected O(n) time; O(n) space.

**Follow-up.** Can sorting reduce auxiliary memory? What if values arrive as a stream?

## 003. Valid Anagram

**Easy** · [Problem](https://leetcode.com/problems/valid-anagram/) · [Compilable Java](java/P003.java)

**Approach and explanation.** For lowercase English letters, count the first string and subtract the second. Every count must finish at zero.

```java
boolean isAnagram(String s, String t) {
  if (s.length() != t.length()) return false;
  int[] f = new int[26];
  for (char c : s.toCharArray()) f[c - 'a']++;
  for (char c : t.toCharArray()) if (--f[c - 'a'] < 0) return false;
  return true;
}
```

**Dry run.** ab/ba: counts a=1,b=1 → subtract b,a → both zero → true.

**Time and space complexity.** O(n+m) time; O(1) space for a fixed alphabet.

**Follow-up.** How would Unicode code points change the representation?

## 004. Two Sum

**Easy** · [Problem](https://leetcode.com/problems/two-sum/) · [Compilable Java](java/P004.java)

**Approach and explanation.** Before recording a value, look for its complement among earlier indices. This prevents using the same element twice.

```java
int[] twoSum(int[] a, int target) {
  Map<Integer, Integer> pos = new HashMap<>();
  for (int i = 0; i < a.length; i++) {
    Integer j = pos.get(target - a[i]);
    if (j != null) return new int[] {j, i};
    pos.put(a[i], i);
  }
  return new int[0];
}
```

**Dry run.** [2,7,11], target 9: store 2→0; at 7 find 2 → [0,1].

**Time and space complexity.** Expected O(n) time; O(n) space.

**Follow-up.** How do sorted input or all matching pairs change the solution?

## 005. Longest Common Prefix

**Easy** · [Problem](https://leetcode.com/problems/longest-common-prefix/) · [Compilable Java](java/P005.java)

**Approach and explanation.** Scan characters of the first string until any other string ends or disagrees.

```java
String longestCommonPrefix(String[] a) {
  if (a.length == 0) return "";
  for (int i = 0; i < a[0].length(); i++)
    for (int j = 1; j < a.length; j++)
      if (i == a[j].length() || a[j].charAt(i) != a[0].charAt(i)) return a[0].substring(0, i);
  return a[0];
}
```

**Dry run.** flower/flow/flight: f and l agree; index 2 differs → fl.

**Time and space complexity.** O(total characters) time; O(1) auxiliary space excluding returned substring.

**Follow-up.** How would you maintain a prefix as new strings arrive?

## 006. Group Anagrams

**Medium** · [Problem](https://leetcode.com/problems/group-anagrams/) · [Compilable Java](java/P006.java)

**Approach and explanation.** A sorted character sequence is a canonical key: two strings share it exactly when their character multisets agree.

```java
List<List<String>> groupAnagrams(String[] words) {
  Map<String, List<String>> groups = new HashMap<>();
  for (String s : words) {
    char[] c = s.toCharArray();
    Arrays.sort(c);
    groups.computeIfAbsent(new String(c), k -> new ArrayList<>()).add(s);
  }
  return new ArrayList<>(groups.values());
}
```

**Dry run.** eat/tea/tan: aet→[eat,tea], ant→[tan].

**Time and space complexity.** O(N L log L) time; O(NL) space, N strings of maximum length L.

**Follow-up.** Can a frequency-vector key avoid sorting?

## 007. Remove Element

**Easy** · [Problem](https://leetcode.com/problems/remove-element/) · [Compilable Java](java/P007.java)

**Approach and explanation.** Compact retained values into the prefix; the write index is the retained count.

```java
int removeElement(int[] a, int val) {
  int w = 0;
  for (int x : a) if (x != val) a[w++] = x;
  return w;
}
```

**Dry run.** [3,2,3,4], val 3: write 2 at 0, 4 at 1 → k=2, prefix [2,4].

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Can you minimize writes when removals are rare?

## 008. Majority Element

**Easy** · [Problem](https://leetcode.com/problems/majority-element/) · [Compilable Java](java/P008.java)

**Approach and explanation.** Boyer–Moore cancels pairs of unequal values. A guaranteed strict majority survives cancellation.

```java
int majorityElement(int[] a) {
  int candidate = 0, count = 0;
  for (int x : a) {
    if (count == 0) candidate = x;
    count += x == candidate ? 1 : -1;
  }
  return candidate;
}
```

**Dry run.** [2,1,2]: candidate 2,count 1 → count 0 → candidate 2,count 1.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How do you verify the result without a majority guarantee?

## 009. Design HashSet

**Easy** · [Problem](https://leetcode.com/problems/design-hashset/) · [Compilable Java](java/P009.java)

**Approach and explanation.** The specified key domain is 0 through 1,000,000, so direct addressing supports membership without collisions.

```java
class MyHashSet {
  private final BitSet keys = new BitSet(1_000_001);

  public void add(int key) {
    keys.set(key);
  }

  public void remove(int key) {
    keys.clear(key);
  }

  public boolean contains(int key) {
    return keys.get(key);
  }
}
```

**Dry run.** add(7) sets bit 7; contains(7) true; remove(7) clears it.

**Time and space complexity.** O(1) per operation; O(U) bits for universe U.

**Follow-up.** How would separate chaining support arbitrary integer keys?

## 010. Design HashMap

**Easy** · [Problem](https://leetcode.com/problems/design-hashmap/) · [Compilable Java](java/P010.java)

**Approach and explanation.** Use a value array and a separate presence bitmap over the bounded key domain; presence distinguishes missing keys from zero values.

```java
class MyHashMap {
  private final int[] values = new int[1_000_001];
  private final BitSet present = new BitSet(1_000_001);

  public void put(int key, int value) {
    values[key] = value;
    present.set(key);
  }

  public int get(int key) {
    return present.get(key) ? values[key] : -1;
  }

  public void remove(int key) {
    present.clear(key);
  }
}
```

**Dry run.** put(2,0); get(2) → 0; remove(2); get(2) → -1.

**Time and space complexity.** O(1) per operation; O(U) space.

**Follow-up.** How would resizing and load factor matter for unbounded keys?

## 011. Sort an Array

**Medium** · [Problem](https://leetcode.com/problems/sort-an-array/) · [Compilable Java](java/P011.java)

**Approach and explanation.** Merge sort recursively sorts halves and merges them into a reusable buffer. Taking the left value on ties preserves stability.

```java
int[] sortArray(int[] a) {
  mergeSort(a, new int[a.length], 0, a.length);
  return a;
}

void mergeSort(int[] a, int[] b, int l, int r) {
  if (r - l < 2) return;
  int m = (l + r) >>> 1;
  mergeSort(a, b, l, m);
  mergeSort(a, b, m, r);
  int i = l, j = m, k = l;
  while (i < m || j < r) b[k++] = (j == r || (i < m && a[i] <= a[j])) ? a[i++] : a[j++];
  System.arraycopy(b, l, a, l, r - l);
}
```

**Dry run.** [3,1,2] → [1,3] and [2] → choose 1,2,3.

**Time and space complexity.** O(n log n) time; O(n) auxiliary space.

**Follow-up.** How does heapsort trade stability for constant auxiliary space?

## 012. Sort Colors

**Medium** · [Problem](https://leetcode.com/problems/sort-colors/) · [Compilable Java](java/P012.java)

**Approach and explanation.** Maintain zero, unknown, and two regions. After swapping a two to the right, examine its replacement before advancing.

```java
void sortColors(int[] a) {
  int l = 0, i = 0, r = a.length - 1;
  while (i <= r) {
    if (a[i] == 0) {
      int t = a[l];
      a[l++] = a[i];
      a[i++] = t;
    } else if (a[i] == 2) {
      int t = a[r];
      a[r--] = a[i];
      a[i] = t;
    } else i++;
  }
}
```

**Dry run.** [2,0,1]: swap 2 with last → [1,0,2]; advance 1; swap 0 left → [0,1,2].

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you sort k distinct colors?

## 013. Top K Frequent Elements

**Medium** · [Problem](https://leetcode.com/problems/top-k-frequent-elements/) · [Compilable Java](java/P013.java)

**Approach and explanation.** Count frequencies, then retain the k largest counts in a min heap. The heap root is the weakest retained candidate.

```java
int[] topKFrequent(int[] a, int k) {
  Map<Integer, Integer> f = new HashMap<>();
  for (int x : a) f.merge(x, 1, Integer::sum);
  PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.comparingInt(f::get));
  for (int x : f.keySet()) {
    q.add(x);
    if (q.size() > k) q.remove();
  }
  int[] out = new int[k];
  for (int i = 0; i < k; i++) out[i] = q.remove();
  return out;
}
```

**Dry run.** [1,1,1,2,2,3], k=2: counts 3,2,1; discard count 1 → {1,2}.

**Time and space complexity.** O(n+u log k) time; O(u+k) space, u distinct values.

**Follow-up.** How would frequency buckets give linear time?

## 014. Encode and Decode Strings

**Medium** · [Problem](https://leetcode.com/problems/encode-and-decode-strings/) · [Compilable Java](java/P014.java)

**Approach and explanation.** Prefix each string with its character length and a delimiter. Decode the length first, then consume exactly that many characters, so delimiters inside content are harmless.

```java
String encode(List<String> words) {
  StringBuilder b = new StringBuilder();
  for (String s : words) b.append(s.length()).append('#').append(s);
  return b.toString();
}

List<String> decode(String s) {
  List<String> out = new ArrayList<>();
  int i = 0;
  while (i < s.length()) {
    int j = s.indexOf('#', i), n = Integer.parseInt(s.substring(i, j));
    out.add(s.substring(j + 1, j + 1 + n));
    i = j + 1 + n;
  }
  return out;
}
```

**Dry run.** [a#,"",bc] → 2#a#0#2#bc → lengths 2,0,2 reconstruct the list.

**Time and space complexity.** O(total encoded length) time and output space.

**Follow-up.** What changes for a byte-oriented network protocol?

## 015. Range Sum Query 2D Immutable

**Medium** · [Problem](https://leetcode.com/problems/range-sum-query-2d-immutable/) · [Compilable Java](java/P015.java)

**Approach and explanation.** Store sums over rectangles from the origin. Inclusion–exclusion adds the full prefix, removes top and left strips, and restores their overlap.

```java
class NumMatrix {
  private final int[][] p;

  public NumMatrix(int[][] a) {
    int r = a.length, c = a[0].length;
    p = new int[r + 1][c + 1];
    for (int i = 0; i < r; i++)
      for (int j = 0; j < c; j++) p[i + 1][j + 1] = a[i][j] + p[i][j + 1] + p[i + 1][j] - p[i][j];
  }

  public int sumRegion(int r1, int c1, int r2, int c2) {
    return p[r2 + 1][c2 + 1] - p[r1][c2 + 1] - p[r2 + 1][c1] + p[r1][c1];
  }
}
```

**Dry run.** [[1,2],[3,4]] has prefix total 10; bottom row query =10−3=7.

**Time and space complexity.** O(RC) construction and space; O(1) per query.

**Follow-up.** What data structure supports point updates?

## 016. Product of Array Except Self

**Medium** · [Problem](https://leetcode.com/problems/product-of-array-except-self/) · [Compilable Java](java/P016.java)

**Approach and explanation.** Store products strictly to the left, then multiply by a running product strictly to the right. No division is needed, including when zeros occur.

```java
int[] productExceptSelf(int[] a) {
  int[] out = new int[a.length];
  int p = 1;
  for (int i = 0; i < a.length; i++) {
    out[i] = p;
    p *= a[i];
  }
  p = 1;
  for (int i = a.length - 1; i >= 0; i--) {
    out[i] *= p;
    p *= a[i];
  }
  return out;
}
```

**Dry run.** [1,2,3,4]: left [1,1,2,6]; right pass gives [24,12,8,6].

**Time and space complexity.** O(n) time; O(1) auxiliary space excluding output.

**Follow-up.** What happens with one zero or two zeros?

## 017. Valid Sudoku

**Medium** · [Problem](https://leetcode.com/problems/valid-sudoku/) · [Compilable Java](java/P017.java)

**Approach and explanation.** Track each digit separately in its row, column, and 3×3 box; any previously occupied slot invalidates the board.

```java
boolean isValidSudoku(char[][] b) {
  boolean[][] rows = new boolean[9][9], cols = new boolean[9][9], boxes = new boolean[9][9];
  for (int r = 0; r < 9; r++)
    for (int c = 0; c < 9; c++)
      if (b[r][c] != '.') {
        int d = b[r][c] - '1', box = r / 3 * 3 + c / 3;
        if (rows[r][d] || cols[c][d] || boxes[box][d]) return false;
        rows[r][d] = cols[c][d] = boxes[box][d] = true;
      }
  return true;
}
```

**Dry run.** Two 5s at (0,0) and (1,1) share box 0 → false even though rows differ.

**Time and space complexity.** O(81) time and O(81) space; both constant for a fixed 9×9 board.

**Follow-up.** How would the indexing generalize to an N×N board?

## 018. Longest Consecutive Sequence

**Medium** · [Problem](https://leetcode.com/problems/longest-consecutive-sequence/) · [Compilable Java](java/P018.java)

**Approach and explanation.** Expand only from values without a predecessor. Every distinct value belongs to exactly one such run. Long arithmetic prevents integer boundary wraparound.

```java
int longestConsecutive(int[] a) {
  Set<Long> s = new HashSet<>();
  for (int x : a) s.add((long) x);
  int best = 0;
  for (long x : s)
    if (!s.contains(x - 1)) {
      long y = x;
      while (s.contains(y)) y++;
      best = Math.max(best, (int) (y - x));
    }
  return best;
}
```

**Dry run.** {100,4,200,1,3,2}: only 1 starts the length-4 run 1,2,3,4.

**Time and space complexity.** Expected O(n) time; O(n) space.

**Follow-up.** How would online insertions merge existing intervals?

## 019. Best Time to Buy And Sell Stock II

**Medium** · [Problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/) · [Compilable Java](java/P019.java)

**Approach and explanation.** With unlimited transactions and no fees, every positive adjacent increase can be collected; splitting an increasing run leaves profit unchanged.

```java
int maxProfit(int[] p) {
  int ans = 0;
  for (int i = 1; i < p.length; i++) ans += Math.max(0, p[i] - p[i - 1]);
  return ans;
}
```

**Dry run.** [7,1,5,3,6,4]: collect 4 and 3 → 7.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How do transaction fees or cooldowns break this greedy rule?

## 020. Majority Element II

**Medium** · [Problem](https://leetcode.com/problems/majority-element-ii/) · [Compilable Java](java/P020.java)

**Approach and explanation.** At most two values exceed n/3. Cancel triples of distinct values to find candidates, then verify actual counts.

```java
List<Integer> majorityElement(int[] a) {
  int x = 0, y = 1, cx = 0, cy = 0;
  for (int v : a) {
    if (v == x) cx++;
    else if (v == y) cy++;
    else if (cx == 0) {
      x = v;
      cx = 1;
    } else if (cy == 0) {
      y = v;
      cy = 1;
    } else {
      cx--;
      cy--;
    }
  }
  cx = cy = 0;
  for (int v : a) {
    if (v == x) cx++;
    else if (v == y) cy++;
  }
  List<Integer> out = new ArrayList<>();
  if (cx > a.length / 3) out.add(x);
  if (cy > a.length / 3) out.add(y);
  return out;
}
```

**Dry run.** [1,2,1,2,1,3]: candidates 1 and 2; counts 3 and 2; only 1 exceeds 2.

**Time and space complexity.** O(n) time; O(1) auxiliary space.

**Follow-up.** How many candidates are required for a threshold of n/k?

## 021. Subarray Sum Equals K

**Medium** · [Problem](https://leetcode.com/problems/subarray-sum-equals-k/) · [Compilable Java](java/P021.java)

**Approach and explanation.** A subarray ending at the current position sums to k when an earlier prefix equals currentPrefix−k. Count prefixes before recording the current one.

```java
int subarraySum(int[] a, int k) {
  Map<Long, Integer> f = new HashMap<>();
  f.put(0L, 1);
  long sum = 0;
  int ans = 0;
  for (int x : a) {
    sum += x;
    ans += f.getOrDefault(sum - k, 0);
    f.merge(sum, 1, Integer::sum);
  }
  return ans;
}
```

**Dry run.** [1,1,1], k=2: prefixes 1,2,3; matches at 2−2=0 and 3−2=1 → 2.

**Time and space complexity.** Expected O(n) time; O(n) space.

**Follow-up.** Why does a sliding window fail with negative values?

## 022. First Missing Positive

**Hard** · [Problem](https://leetcode.com/problems/first-missing-positive/) · [Compilable Java](java/P022.java)

**Approach and explanation.** Place each value v in [1,n] at index v−1. Stop swapping duplicates; the first mismatched position identifies the missing positive. Mutates input.

```java
int firstMissingPositive(int[] a) {
  int n = a.length;
  for (int i = 0; i < n; i++)
    while (a[i] > 0 && a[i] <= n && a[a[i] - 1] != a[i]) {
      int j = a[i] - 1, t = a[j];
      a[j] = a[i];
      a[i] = t;
    }
  for (int i = 0; i < n; i++) if (a[i] != i + 1) return i + 1;
  return n + 1;
}
```

**Dry run.** [3,4,-1,1] → [-1,4,3,1] → [-1,1,3,4] → [1,-1,3,4]; index 1 misses 2.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why can the nested swapping loop still take only linear time?
