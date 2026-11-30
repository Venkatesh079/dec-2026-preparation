import java.util.*;

public class P205 {
    int maxCoins(int[] nums) {
      int n = nums.length;
      int[] a = new int[n + 2];
      a[0] = a[n + 1] = 1;
      System.arraycopy(nums, 0, a, 1, n);
      int[][] dp = new int[n + 2][n + 2];
      for (int len = 1; len <= n; len++)
        for (int l = 1; l + len - 1 <= n; l++) {
          int r = l + len - 1;
          for (int k = l; k <= r; k++)
            dp[l][r] = Math.max(dp[l][r], dp[l][k - 1] + a[l - 1] * a[k] * a[r + 1] + dp[k + 1][r]);
        }
      return dp[1][n];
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
