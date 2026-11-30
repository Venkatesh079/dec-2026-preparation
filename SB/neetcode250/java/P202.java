import java.util.*;

public class P202 {
    int longestIncreasingPath(int[][] a) {
      int[][] memo = new int[a.length][a[0].length];
      int best = 0;
      for (int r = 0; r < a.length; r++)
        for (int c = 0; c < a[0].length; c++) best = Math.max(best, path(a, r, c, memo));
      return best;
    }
    
    int path(int[][] a, int r, int c, int[][] memo) {
      if (memo[r][c] > 0) return memo[r][c];
      int best = 1;
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      for (int[] d : dirs) {
        int x = r + d[0], y = c + d[1];
        if (x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y] > a[r][c])
          best = Math.max(best, 1 + path(a, x, y, memo));
      }
      return memo[r][c] = best;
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
