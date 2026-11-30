import java.util.*;

public class P201 {
    int stoneGameII(int[] piles) {
      int n = piles.length;
      int[] sum = new int[n + 1];
      for (int i = n - 1; i >= 0; i--) sum[i] = sum[i + 1] + piles[i];
      return game(0, 1, sum, new Integer[n][n + 1]);
    }
    
    int game(int i, int m, int[] sum, Integer[][] memo) {
      int n = sum.length - 1;
      if (i >= n) return 0;
      if (2 * m >= n - i) return sum[i];
      if (memo[i][m] != null) return memo[i][m];
      int best = 0;
      for (int x = 1; x <= 2 * m; x++)
        best = Math.max(best, sum[i] - game(i + x, Math.max(m, x), sum, memo));
      return memo[i][m] = best;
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
