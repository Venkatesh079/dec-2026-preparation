import java.util.*;

public class P234 {
    void setZeroes(int[][] a) {
      boolean row = false, col = false;
      for (int x : a[0]) if (x == 0) row = true;
      for (int[] r : a) if (r[0] == 0) col = true;
      for (int r = 1; r < a.length; r++)
        for (int c = 1; c < a[0].length; c++) if (a[r][c] == 0) a[r][0] = a[0][c] = 0;
      for (int r = 1; r < a.length; r++)
        for (int c = 1; c < a[0].length; c++) if (a[r][0] == 0 || a[0][c] == 0) a[r][c] = 0;
      if (row) Arrays.fill(a[0], 0);
      if (col) for (int[] r : a) r[0] = 0;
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
