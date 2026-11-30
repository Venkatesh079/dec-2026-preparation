import java.util.*;

public class P213 {
    boolean canReach(String s, int minJump, int maxJump) {
      boolean[] dp = new boolean[s.length()];
      dp[0] = s.charAt(0) == '0';
      int count = 0;
      for (int i = 1; i < s.length(); i++) {
        if (i >= minJump && dp[i - minJump]) count++;
        if (i > maxJump && dp[i - maxJump - 1]) count--;
        dp[i] = s.charAt(i) == '0' && count > 0;
      }
      return dp[s.length() - 1];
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
