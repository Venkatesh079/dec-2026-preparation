import java.util.*;

public class P199 {
    boolean isInterleave(String a, String b, String s) {
      if (a.length() + b.length() != s.length()) return false;
      boolean[][] dp = new boolean[a.length() + 1][b.length() + 1];
      dp[0][0] = true;
      for (int i = 0; i <= a.length(); i++)
        for (int j = 0; j <= b.length(); j++) {
          if (i > 0) dp[i][j] |= dp[i - 1][j] && a.charAt(i - 1) == s.charAt(i + j - 1);
          if (j > 0) dp[i][j] |= dp[i][j - 1] && b.charAt(j - 1) == s.charAt(i + j - 1);
        }
      return dp[a.length()][b.length()];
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
