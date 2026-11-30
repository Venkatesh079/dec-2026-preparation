import java.util.*;

public class P192 {
    int uniquePathsWithObstacles(int[][] a) {
      int[] dp = new int[a[0].length];
      dp[0] = 1;
      for (int[] row : a)
        for (int c = 0; c < row.length; c++) {
          if (row[c] == 1) dp[c] = 0;
          else if (c > 0) dp[c] += dp[c - 1];
        }
      return dp[dp.length - 1];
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
