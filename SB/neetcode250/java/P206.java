import java.util.*;

public class P206 {
    boolean isMatch(String s, String p) {
      int m = s.length(), n = p.length();
      boolean[][] dp = new boolean[m + 1][n + 1];
      dp[m][n] = true;
      for (int i = m; i >= 0; i--)
        for (int j = n - 1; j >= 0; j--) {
          boolean first = i < m && (p.charAt(j) == '.' || p.charAt(j) == s.charAt(i));
          if (j + 1 < n && p.charAt(j + 1) == '*') dp[i][j] = dp[i][j + 2] || (first && dp[i + 1][j]);
          else dp[i][j] = first && dp[i + 1][j + 1];
        }
      return dp[0][0];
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
