import java.util.*;

public class P198 {
    int findTargetSumWays(int[] a, int target) {
      int sum = Arrays.stream(a).sum();
      if (Math.abs((long) target) > sum || ((sum + target) & 1) != 0) return 0;
      int p = (sum + target) / 2;
      int[] dp = new int[p + 1];
      dp[0] = 1;
      for (int x : a) for (int s = p; s >= x; s--) dp[s] += dp[s - x];
      return dp[p];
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
