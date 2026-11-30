# Tries

[Back to index](README.md)

## 139. Implement Trie Prefix Tree

**Medium** · [Problem](https://leetcode.com/problems/implement-trie-prefix-tree/) · [Compilable Java](java/P139.java)

**Approach and explanation.** Each trie edge consumes one lowercase character. A terminal flag distinguishes complete words from prefixes.

```java
class Trie {
  Trie[] children = new Trie[26];
  boolean terminal;

  public void insert(String word) {
    Trie p = this;
    for (char c : word.toCharArray()) {
      int i = c - 'a';
      if (p.children[i] == null) p.children[i] = new Trie();
      p = p.children[i];
    }
    p.terminal = true;
  }

  Trie node(String s) {
    Trie p = this;
    for (char c : s.toCharArray()) {
      p = p.children[c - 'a'];
      if (p == null) return null;
    }
    return p;
  }

  public boolean search(String word) {
    Trie p = node(word);
    return p != null && p.terminal;
  }

  public boolean startsWith(String prefix) {
    return node(prefix) != null;
  }
}
```

**Dry run.** insert apple: a→p→p→l→e terminal; search app false; startsWith app true.

**Time and space complexity.** O(L) per operation; O(total inserted characters) space.

**Follow-up.** How would sparse maps trade memory for lookup overhead?

## 140. Design Add And Search Words Data Structure

**Medium** · [Problem](https://leetcode.com/problems/design-add-and-search-words-data-structure/) · [Compilable Java](java/P140.java)

**Approach and explanation.** Store a trie; ordinary search characters follow one edge while a dot branches over every existing child.

```java
class WordDictionary {
  static class T {
    T[] next = new T[26];
    boolean end;
  }

  T root = new T();

  public void addWord(String word) {
    T p = root;
    for (char c : word.toCharArray()) {
      int i = c - 'a';
      if (p.next[i] == null) p.next[i] = new T();
      p = p.next[i];
    }
    p.end = true;
  }

  public boolean search(String word) {
    return match(root, word, 0);
  }

  boolean match(T p, String s, int i) {
    if (p == null) return false;
    if (i == s.length()) return p.end;
    char c = s.charAt(i);
    if (c != '.') return match(p.next[c - 'a'], s, i + 1);
    for (T x : p.next) if (x != null && match(x, s, i + 1)) return true;
    return false;
  }
}
```

**Dry run.** add bad,dad; search .ad explores root children and finds bad →true.

**Time and space complexity.** Add O(L); search O(26^L) loose worst-case bound, bounded by visited trie states; storage O(total characters).

**Follow-up.** How would a star wildcard change the state space?

## 141. Extra Characters in a String

**Medium** · [Problem](https://leetcode.com/problems/extra-characters-in-a-string/) · [Compilable Java](java/P141.java)

**Approach and explanation.** Suffix DP either treats the current character as extra or consumes a matching dictionary word at no added cost. This version uses a hash set rather than a trie.

```java
int minExtraChar(String s, String[] dictionary) {
  Set<String> words = new HashSet<>(Arrays.asList(dictionary));
  int n = s.length();
  int[] dp = new int[n + 1];
  for (int i = n - 1; i >= 0; i--) {
    dp[i] = 1 + dp[i + 1];
    for (int j = i + 1; j <= n; j++)
      if (words.contains(s.substring(i, j))) dp[i] = Math.min(dp[i], dp[j]);
  }
  return dp[0];
}
```

**Dry run.** leetscode with leet,code: take leet, skip s, take code →1.

**Time and space complexity.** O(n³+D) time including Java substring copying; O(n+D) space, D dictionary character total.

**Follow-up.** How does a trie reduce substring allocation?

## 142. Word Search II

**Hard** · [Problem](https://leetcode.com/problems/word-search-ii/) · [Compilable Java](java/P142.java)

**Approach and explanation.** Build a lowercase trie for all words, then DFS the board following only trie prefixes. Clear a terminal word after finding it to avoid duplicate output. Restore board cells after each branch.

```java
static class T {
  T[] next = new T[26];
  String word;
}

List<String> findWords(char[][] board, String[] words) {
  T root = new T();
  for (String s : words) {
    T p = root;
    for (char c : s.toCharArray()) {
      int i = c - 'a';
      if (p.next[i] == null) p.next[i] = new T();
      p = p.next[i];
    }
    p.word = s;
  }
  List<String> out = new ArrayList<>();
  for (int r = 0; r < board.length; r++)
    for (int c = 0; c < board[0].length; c++) dfs(board, r, c, root, out);
  return out;
}

void dfs(char[][] b, int r, int c, T p, List<String> out) {
  if (r < 0 || c < 0 || r == b.length || c == b[0].length || b[r][c] == '#') return;
  char ch = b[r][c];
  p = p.next[ch - 'a'];
  if (p == null) return;
  if (p.word != null) {
    out.add(p.word);
    p.word = null;
  }
  b[r][c] = '#';
  dfs(b, r + 1, c, p, out);
  dfs(b, r - 1, c, p, out);
  dfs(b, r, c + 1, p, out);
  dfs(b, r, c - 1, p, out);
  b[r][c] = ch;
}
```

**Dry run.** board[[a,b],[c,d]], words[ab,abd,ac]: paths a→b and a→b→d and a→c find all three.

**Time and space complexity.** O(D+RC·4^L) loose time bound; O(D+L) auxiliary space plus output, D dictionary characters, L longest word.

**Follow-up.** How can deleting exhausted trie branches prune later searches?
