import java.util.*;

public class P063 {
    boolean searchMatrix(int[][] a, int target) {
      if (a.length == 0 || a[0].length == 0) return false;
      int c = a[0].length, l = 0, r = a.length * c - 1;
      while (l <= r) {
        int m = l + (r - l) / 2, v = a[m / c][m % c];
        if (v == target) return true;
        if (v < target) l = m + 1;
        else r = m - 1;
      }
      return false;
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
