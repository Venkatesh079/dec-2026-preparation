import java.util.*;

public class P152 {
    void solve(char[][] b) {
      if (b.length == 0) return;
      int r = b.length, c = b[0].length;
      for (int i = 0; i < r; i++) {
        safe(b, i, 0);
        safe(b, i, c - 1);
      }
      for (int j = 0; j < c; j++) {
        safe(b, 0, j);
        safe(b, r - 1, j);
      }
      for (int i = 0; i < r; i++) for (int j = 0; j < c; j++) b[i][j] = b[i][j] == '#' ? 'O' : 'X';
    }
    
    void safe(char[][] b, int r, int c) {
      if (r < 0 || c < 0 || r == b.length || c == b[0].length || b[r][c] != 'O') return;
      b[r][c] = '#';
      safe(b, r + 1, c);
      safe(b, r - 1, c);
      safe(b, r, c + 1);
      safe(b, r, c - 1);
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
