# Backtracking

[Back to index](README.md)

## 122. Sum of All Subsets XOR Total

**Easy** · [Problem](https://leetcode.com/problems/sum-of-all-subset-xor-totals/) · [Compilable Java](java/P122.java)

**Approach and explanation.** Explore exclude/include choices while carrying the current XOR, summing the value at each leaf.

```java
int subsetXORSum(int[] a) {
  return xor(a, 0, 0);
}

int xor(int[] a, int i, int value) {
  return i == a.length ? value : xor(a, i + 1, value) + xor(a, i + 1, value ^ a[i]);
}
```

**Dry run.** [1,3]: subset XORs0,1,3,2 →6.

**Time and space complexity.** O(2^n) time; O(n) stack.

**Follow-up.** Why does OR(all values)×2^(n−1) give the same total?

## 123. Subsets

**Medium** · [Problem](https://leetcode.com/problems/subsets/) · [Compilable Java](java/P123.java)

**Approach and explanation.** Add the current subset, then choose each possible next index. Increasing indices enumerate every subset exactly once.

```java
List<List<Integer>> subsets(int[] a) {
  List<List<Integer>> out = new ArrayList<>();
  sub(a, 0, new ArrayList<>(), out);
  return out;
}

void sub(int[] a, int start, List<Integer> path, List<List<Integer>> out) {
  out.add(new ArrayList<>(path));
  for (int i = start; i < a.length; i++) {
    path.add(a[i]);
    sub(a, i + 1, path, out);
    path.remove(path.size() - 1);
  }
}
```

**Dry run.** [1,2]: [] →[1] →[1,2] →[2].

**Time and space complexity.** O(n2^n) time and output space; O(n) auxiliary stack/path.

**Follow-up.** What changes when input contains duplicates?

## 124. Combination Sum

**Medium** · [Problem](https://leetcode.com/problems/combination-sum/) · [Compilable Java](java/P124.java)

**Approach and explanation.** Sort positive candidates. Choose candidates in nondecreasing index order, allowing reuse of the chosen index. Stop when the remaining target reaches zero.

```java
List<List<Integer>> combinationSum(int[] a, int target) {
  Arrays.sort(a);
  List<List<Integer>> out = new ArrayList<>();
  cs(a, 0, target, new ArrayList<>(), out);
  return out;
}

void cs(int[] a, int start, int rem, List<Integer> p, List<List<Integer>> out) {
  if (rem == 0) {
    out.add(new ArrayList<>(p));
    return;
  }
  for (int i = start; i < a.length && a[i] <= rem; i++) {
    p.add(a[i]);
    cs(a, i, rem - a[i], p, out);
    p.remove(p.size() - 1);
  }
}
```

**Dry run.** [2,3,6,7],target7: 2,2,3 succeeds;7 succeeds →[[2,2,3],[7]].

**Time and space complexity.** O(n^(T/m+1)·(T/m+1)) loose upper time bound; O(T/m) auxiliary depth plus output, m minimum positive candidate.

**Follow-up.** Why do zero or negative candidates invalidate this termination rule?

## 125. Combination Sum II

**Medium** · [Problem](https://leetcode.com/problems/combination-sum-ii/) · [Compilable Java](java/P125.java)

**Approach and explanation.** Sort, use each position at most once, and skip equal values at the same recursion depth. Equal values at deeper levels remain available.

```java
List<List<Integer>> combinationSum2(int[] a, int target) {
  Arrays.sort(a);
  List<List<Integer>> out = new ArrayList<>();
  cs(a, 0, target, new ArrayList<>(), out);
  return out;
}

void cs(int[] a, int start, int rem, List<Integer> p, List<List<Integer>> out) {
  if (rem == 0) {
    out.add(new ArrayList<>(p));
    return;
  }
  for (int i = start; i < a.length && a[i] <= rem; i++) {
    if (i > start && a[i] == a[i - 1]) continue;
    p.add(a[i]);
    cs(a, i + 1, rem - a[i], p, out);
    p.remove(p.size() - 1);
  }
}
```

**Dry run.** [1,1,2],target2: take1 then second1 →[1,1]; skip duplicate first choice; take2 →[2].

**Time and space complexity.** O(n2^n) upper time bound; O(n) auxiliary space plus output.

**Follow-up.** Why must duplicate skipping compare i with start?

## 126. Combinations

**Medium** · [Problem](https://leetcode.com/problems/combinations/) · [Compilable Java](java/P126.java)

**Approach and explanation.** Choose increasing values and prune when too few values remain to fill the combination.

```java
List<List<Integer>> combine(int n, int k) {
  List<List<Integer>> out = new ArrayList<>();
  choose(n, k, 1, new ArrayList<>(), out);
  return out;
}

void choose(int n, int k, int start, List<Integer> p, List<List<Integer>> out) {
  if (p.size() == k) {
    out.add(new ArrayList<>(p));
    return;
  }
  for (int x = start; x <= n - (k - p.size()) + 1; x++) {
    p.add(x);
    choose(n, k, x + 1, p, out);
    p.remove(p.size() - 1);
  }
}
```

**Dry run.** n3,k2 →[1,2],[1,3],[2,3].

**Time and space complexity.** O(k·C(n,k)) time/output space; O(k) auxiliary.

**Follow-up.** How can combinations be generated iteratively in lexicographic order?

## 127. Permutations

**Medium** · [Problem](https://leetcode.com/problems/permutations/) · [Compilable Java](java/P127.java)

**Approach and explanation.** Fill the next permutation position with each unused input index. Restore the used flag after exploring the branch.

```java
List<List<Integer>> permute(int[] a) {
  List<List<Integer>> out = new ArrayList<>();
  perm(a, new boolean[a.length], new ArrayList<>(), out);
  return out;
}

void perm(int[] a, boolean[] used, List<Integer> p, List<List<Integer>> out) {
  if (p.size() == a.length) {
    out.add(new ArrayList<>(p));
    return;
  }
  for (int i = 0; i < a.length; i++)
    if (!used[i]) {
      used[i] = true;
      p.add(a[i]);
      perm(a, used, p, out);
      p.remove(p.size() - 1);
      used[i] = false;
    }
}
```

**Dry run.** [1,2]: choose1 then2 →[1,2]; choose2 then1 →[2,1].

**Time and space complexity.** O(n·n!) time/output space; O(n) auxiliary.

**Follow-up.** How would in-place swapping avoid the used array?

## 128. Subsets II

**Medium** · [Problem](https://leetcode.com/problems/subsets-ii/) · [Compilable Java](java/P128.java)

**Approach and explanation.** Sort and skip equal choices at the same depth, retaining repetitions chosen at different depths.

```java
List<List<Integer>> subsetsWithDup(int[] a) {
  Arrays.sort(a);
  List<List<Integer>> out = new ArrayList<>();
  sub(a, 0, new ArrayList<>(), out);
  return out;
}

void sub(int[] a, int start, List<Integer> p, List<List<Integer>> out) {
  out.add(new ArrayList<>(p));
  for (int i = start; i < a.length; i++) {
    if (i > start && a[i] == a[i - 1]) continue;
    p.add(a[i]);
    sub(a, i + 1, p, out);
    p.remove(p.size() - 1);
  }
}
```

**Dry run.** [1,2,2] →[],[1],[1,2],[1,2,2],[2],[2,2].

**Time and space complexity.** O(n2^n) upper time/output bound; O(n) auxiliary.

**Follow-up.** Why would deduplicating completed subsets waste work?

## 129. Permutations II

**Medium** · [Problem](https://leetcode.com/problems/permutations-ii/) · [Compilable Java](java/P129.java)

**Approach and explanation.** Sort, track used indices, and require the earlier equal value to be used before selecting a later equal value at the current position.

```java
List<List<Integer>> permuteUnique(int[] a) {
  Arrays.sort(a);
  List<List<Integer>> out = new ArrayList<>();
  perm(a, new boolean[a.length], new ArrayList<>(), out);
  return out;
}

void perm(int[] a, boolean[] used, List<Integer> p, List<List<Integer>> out) {
  if (p.size() == a.length) {
    out.add(new ArrayList<>(p));
    return;
  }
  for (int i = 0; i < a.length; i++) {
    if (used[i] || (i > 0 && a[i] == a[i - 1] && !used[i - 1])) continue;
    used[i] = true;
    p.add(a[i]);
    perm(a, used, p, out);
    p.remove(p.size() - 1);
    used[i] = false;
  }
}
```

**Dry run.** [1,1,2] →[1,1,2],[1,2,1],[2,1,1].

**Time and space complexity.** O(n·n!) upper time/output bound; O(n) auxiliary.

**Follow-up.** Explain why skipping a later equal value only when the earlier one is unused is correct.

## 130. Generate Parentheses

**Medium** · [Problem](https://leetcode.com/problems/generate-parentheses/) · [Compilable Java](java/P130.java)

**Approach and explanation.** Add an opening bracket if fewer than n have been used; add a closing bracket only if it cannot exceed the number of openings.

```java
List<String> generateParenthesis(int n) {
  List<String> out = new ArrayList<>();
  gen(n, 0, 0, new StringBuilder(), out);
  return out;
}

void gen(int n, int open, int close, StringBuilder p, List<String> out) {
  if (p.length() == 2 * n) {
    out.add(p.toString());
    return;
  }
  if (open < n) {
    p.append('(');
    gen(n, open + 1, close, p, out);
    p.setLength(p.length() - 1);
  }
  if (close < open) {
    p.append(')');
    gen(n, open, close + 1, p, out);
    p.setLength(p.length() - 1);
  }
}
```

**Dry run.** n2: (( →(()) and () →()() ; no prefix can have more closes than opens.

**Time and space complexity.** O(n·C_n) time/output size; O(n) auxiliary, C_n nth Catalan number.

**Follow-up.** Why is generating all binary strings asymptotically wasteful?

## 131. Word Search

**Medium** · [Problem](https://leetcode.com/problems/word-search/) · [Compilable Java](java/P131.java)

**Approach and explanation.** Start DFS at every cell. Mark a matched cell temporarily, explore four neighbors for the next character, then restore it even on success.

```java
boolean exist(char[][] b, String word) {
  for (int r = 0; r < b.length; r++)
    for (int c = 0; c < b[0].length; c++) if (find(b, word, r, c, 0)) return true;
  return false;
}

boolean find(char[][] b, String s, int r, int c, int i) {
  if (i == s.length()) return true;
  if (r < 0 || c < 0 || r == b.length || c == b[0].length || b[r][c] != s.charAt(i)) return false;
  char old = b[r][c];
  b[r][c] = '#';
  boolean ok =
      find(b, s, r + 1, c, i + 1)
          || find(b, s, r - 1, c, i + 1)
          || find(b, s, r, c + 1, i + 1)
          || find(b, s, r, c - 1, i + 1);
  b[r][c] = old;
  return ok;
}
```

**Dry run.** [[A,B],[C,D]], ABD: A→B→D succeeds; A cannot be reused within that path.

**Time and space complexity.** O(RC·4^L) loose upper time bound; O(L) stack, L word length.

**Follow-up.** How can letter-frequency checks prune impossible words?

## 132. Palindrome Partitioning

**Medium** · [Problem](https://leetcode.com/problems/palindrome-partitioning/) · [Compilable Java](java/P132.java)

**Approach and explanation.** Try every palindromic prefix of the remaining suffix, then recursively partition the suffix after it.

```java
List<List<String>> partition(String s) {
  List<List<String>> out = new ArrayList<>();
  parts(s, 0, new ArrayList<>(), out);
  return out;
}

void parts(String s, int start, List<String> p, List<List<String>> out) {
  if (start == s.length()) {
    out.add(new ArrayList<>(p));
    return;
  }
  for (int end = start; end < s.length(); end++) {
    int l = start, r = end;
    while (l < r && s.charAt(l) == s.charAt(r)) {
      l++;
      r--;
    }
    if (l < r) continue;
    p.add(s.substring(start, end + 1));
    parts(s, end + 1, p, out);
    p.remove(p.size() - 1);
  }
}
```

**Dry run.** aab: choose a,a,b →[a,a,b]; choose aa,b →[aa,b].

**Time and space complexity.** O(n²2^n) loose upper time bound including palindrome tests; O(n) auxiliary plus output.

**Follow-up.** How would a palindrome DP table avoid repeated checks?

## 133. Letter Combinations of a Phone Number

**Medium** · [Problem](https://leetcode.com/problems/letter-combinations-of-a-phone-number/) · [Compilable Java](java/P133.java)

**Approach and explanation.** Build combinations one digit at a time by extending every current prefix with each mapped letter.

```java
List<String> letterCombinations(String digits) {
  List<String> out = new ArrayList<>();
  if (digits.isEmpty()) return out;
  out.add("");
  String[] map = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};
  for (char d : digits.toCharArray()) {
    List<String> next = new ArrayList<>();
    for (String p : out) for (char c : map[d - '0'].toCharArray()) next.add(p + c);
    out = next;
  }
  return out;
}
```

**Dry run.** 23: [a,b,c] →[ad,ae,af,bd,be,bf,cd,ce,cf].

**Time and space complexity.** O(n4^n) upper time/output bound; O(n4^n) space.

**Follow-up.** How could a lazy iterator avoid storing every result?

## 134. Matchsticks to Square

**Medium** · [Problem](https://leetcode.com/problems/matchsticks-to-square/) · [Compilable Java](java/P134.java)

**Approach and explanation.** Assign descending-length sticks to four bounded side sums. Equal empty sides are symmetric, so try only one empty side. Total length must be divisible by four.

```java
boolean makesquare(int[] a) {
  int sum = Arrays.stream(a).sum();
  if (sum % 4 != 0) return false;
  Arrays.sort(a);
  return fill(a, a.length - 1, new int[4], sum / 4);
}

boolean fill(int[] a, int i, int[] sides, int target) {
  if (i < 0) return true;
  for (int j = 0; j < 4; j++) {
    if (sides[j] + a[i] > target) continue;
    sides[j] += a[i];
    if (fill(a, i - 1, sides, target)) return true;
    sides[j] -= a[i];
    if (sides[j] == 0) break;
  }
  return false;
}
```

**Dry run.** [1,1,2,2,2]: target2; place three2s on three sides and1+1 on fourth →true.

**Time and space complexity.** O(4^n+n log n) time; O(n) stack and O(1) side array.

**Follow-up.** Why does processing large sticks first prune sooner?

## 135. Partition to K Equal Sum Subsets

**Medium** · [Problem](https://leetcode.com/problems/partition-to-k-equal-sum-subsets/) · [Compilable Java](java/P135.java)

**Approach and explanation.** Assign descending positive values to k equal-capacity buckets. The total sum fixes the target; symmetric empty buckets need only one trial.

```java
boolean canPartitionKSubsets(int[] a, int k) {
  int sum = Arrays.stream(a).sum();
  if (k > a.length || sum % k != 0) return false;
  Arrays.sort(a);
  return fill(a, a.length - 1, new int[k], sum / k);
}

boolean fill(int[] a, int i, int[] buckets, int target) {
  if (i < 0) return true;
  for (int j = 0; j < buckets.length; j++) {
    if (buckets[j] + a[i] > target) continue;
    buckets[j] += a[i];
    if (fill(a, i - 1, buckets, target)) return true;
    buckets[j] -= a[i];
    if (buckets[j] == 0) break;
  }
  return false;
}
```

**Dry run.** [4,3,2,3,5,2,1],k4,target5 →[5],[4,1],[3,2],[3,2].

**Time and space complexity.** O(k^n+n log n) time; O(n+k) auxiliary space.

**Follow-up.** How can a bitmask DP improve repeated-state handling?

## 136. N Queens

**Hard** · [Problem](https://leetcode.com/problems/n-queens/) · [Compilable Java](java/P136.java)

**Approach and explanation.** Place one queen per row while tracking occupied columns and both diagonal families. Backtrack after each legal placement.

```java
List<List<String>> solveNQueens(int n) {
  List<List<String>> out = new ArrayList<>();
  char[][] b = new char[n][n];
  for (char[] row : b) Arrays.fill(row, '.');
  queens(0, b, new boolean[n], new boolean[2 * n], new boolean[2 * n], out);
  return out;
}

void queens(
    int r, char[][] b, boolean[] cols, boolean[] d1, boolean[] d2, List<List<String>> out) {
  int n = b.length;
  if (r == n) {
    List<String> board = new ArrayList<>();
    for (char[] row : b) board.add(new String(row));
    out.add(board);
    return;
  }
  for (int c = 0; c < n; c++) {
    int x = r - c + n, y = r + c;
    if (cols[c] || d1[x] || d2[y]) continue;
    cols[c] = d1[x] = d2[y] = true;
    b[r][c] = 'Q';
    queens(r + 1, b, cols, d1, d2, out);
    b[r][c] = '.';
    cols[c] = d1[x] = d2[y] = false;
  }
}
```

**Dry run.** n4: row columns[1,3,0,2] form one board; mirrored[2,0,3,1] forms the other.

**Time and space complexity.** O(n!·n+n²S) upper time bound for S solutions; O(n²) board plus O(n) stack, excluding output.

**Follow-up.** How can bit masks represent available columns and diagonals?

## 137. N Queens II

**Hard** · [Problem](https://leetcode.com/problems/n-queens-ii/) · [Compilable Java](java/P137.java)

**Approach and explanation.** Use the same row-by-row constraint search as N Queens, but count completed boards rather than materializing them.

```java
int totalNQueens(int n) {
  return queens(0, n, new boolean[n], new boolean[2 * n], new boolean[2 * n]);
}

int queens(int r, int n, boolean[] cols, boolean[] d1, boolean[] d2) {
  if (r == n) return 1;
  int ans = 0;
  for (int c = 0; c < n; c++) {
    int x = r - c + n, y = r + c;
    if (cols[c] || d1[x] || d2[y]) continue;
    cols[c] = d1[x] = d2[y] = true;
    ans += queens(r + 1, n, cols, d1, d2);
    cols[c] = d1[x] = d2[y] = false;
  }
  return ans;
}
```

**Dry run.** n1 places the only queen →1; n2 exhausts legal branches →0.

**Time and space complexity.** O(n·n!) upper time bound; O(n) space.

**Follow-up.** How can symmetry halve the first-row search?

## 138. Word Break II

**Hard** · [Problem](https://leetcode.com/problems/word-break-ii/) · [Compilable Java](java/P138.java)

**Approach and explanation.** Memoize all valid sentences starting at each index. For each dictionary prefix, prepend it to every valid sentence of the remaining suffix.

```java
List<String> wordBreak(String s, List<String> wordDict) {
  return sentences(s, 0, new HashSet<>(wordDict), new HashMap<>());
}

List<String> sentences(String s, int i, Set<String> dict, Map<Integer, List<String>> memo) {
  if (memo.containsKey(i)) return memo.get(i);
  List<String> out = new ArrayList<>();
  if (i == s.length()) out.add("");
  for (int j = i + 1; j <= s.length(); j++) {
    String word = s.substring(i, j);
    if (dict.contains(word))
      for (String tail : sentences(s, j, dict, memo))
        out.add(word + (tail.isEmpty() ? "" : " " + tail));
  }
  memo.put(i, out);
  return out;
}
```

**Dry run.** catsanddog with cat,cats,and,sand,dog → cat sand dog; cats and dog.

**Time and space complexity.** O(n³+n²2^n) loose upper time bound including string copying/output; O(n²+n²2^n) upper space bound.

**Follow-up.** How can a feasibility DP prune suffixes with no solution?
