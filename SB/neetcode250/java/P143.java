import java.util.*;

public class P143 {
    int islandPerimeter(int[][] a) {
      int ans = 0;
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      for (int r = 0; r < a.length; r++)
        for (int c = 0; c < a[0].length; c++)
          if (a[r][c] == 1) {
            ans += 4;
            for (int[] d : dirs) {
              int x = r + d[0], y = c + d[1];
              if (x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y] == 1) ans--;
            }
          }
      return ans;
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
