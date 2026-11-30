import java.util.*;

public class P131 {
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
