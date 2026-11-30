import java.util.*;

public class P195 {
    int lastStoneWeightII(int[] stones) {
      int sum = Arrays.stream(stones).sum(), half = sum / 2;
      boolean[] dp = new boolean[half + 1];
      dp[0] = true;
      for (int x : stones) for (int s = half; s >= x; s--) dp[s] |= dp[s - x];
      for (int s = half; s >= 0; s--) if (dp[s]) return sum - 2 * s;
      return sum;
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
