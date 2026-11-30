import java.util.*;

public class P101 {
    Node construct(int[][] grid) {
      return quad(grid, 0, 0, grid.length);
    }
    
    Node quad(int[][] a, int r, int c, int size) {
      boolean same = true;
      for (int i = r; i < r + size; i++)
        for (int j = c; j < c + size; j++) if (a[i][j] != a[r][c]) same = false;
      if (same) return new Node(a[r][c] == 1, true);
      int h = size / 2;
      return new Node(
          false,
          false,
          quad(a, r, c, h),
          quad(a, r, c + h, h),
          quad(a, r + h, c, h),
          quad(a, r + h, c + h, h));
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
