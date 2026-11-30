import java.util.*;

public class P203 {
    int numDistinct(String s, String t) {
      java.math.BigInteger[] dp = new java.math.BigInteger[t.length() + 1];
      Arrays.fill(dp, java.math.BigInteger.ZERO);
      dp[0] = java.math.BigInteger.ONE;
      for (char c : s.toCharArray())
        for (int j = t.length(); j >= 1; j--) if (c == t.charAt(j - 1)) dp[j] = dp[j].add(dp[j - 1]);
      return dp[t.length()].intValueExact();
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
