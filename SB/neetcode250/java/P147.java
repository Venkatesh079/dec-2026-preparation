import java.util.*;

public class P147 {
    int maxAreaOfIsland(int[][] a) {
      int best = 0;
      for (int r = 0; r < a.length; r++)
        for (int c = 0; c < a[0].length; c++) best = Math.max(best, area(a, r, c));
      return best;
    }
    
    int area(int[][] a, int r, int c) {
      if (r < 0 || c < 0 || r == a.length || c == a[0].length || a[r][c] == 0) return 0;
      a[r][c] = 0;
      return 1 + area(a, r + 1, c) + area(a, r - 1, c) + area(a, r, c + 1) + area(a, r, c - 1);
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
