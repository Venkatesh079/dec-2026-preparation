import java.util.*;

public class P142 {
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

    // Judge-provided types and APIs, included here so each file compiles locally.
    static class ListNode { int val; ListNode next; ListNode(int v){val=v;} }
    static class TreeNode { int val; TreeNode left,right; TreeNode(int v){val=v;} }
    static class Node {
        int val; boolean isLeaf; Node next,random,topLeft,topRight,bottomLeft,bottomRight;
        List<Node> neighbors=new ArrayList<>();
        Node(int v){val=v;}
        Node(boolean v,boolean leaf){val=v?1:0;isLeaf=leaf;}
        Node(boolean v,boolean leaf,Node tl,Node tr,Node bl,Node br){this(v,leaf);topLeft=tl;topRight=tr;bottomLeft=bl;bottomRight=br;}
    }
    interface MountainArray { int get(int index); int length(); }
    int hiddenNumber=1;
    int guess(int number){return Integer.compare(hiddenNumber,number);}
}
