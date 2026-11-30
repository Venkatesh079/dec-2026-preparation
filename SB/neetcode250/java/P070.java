import java.util.*;

public class P070 {
    int splitArray(int[] a, int k) {
      int l = 0, r = 0;
      for (int x : a) {
        l = Math.max(l, x);
        r += x;
      }
      while (l < r) {
        int m = l + (r - l) / 2, parts = 1, sum = 0;
        for (int x : a) {
          if (sum + x > m) {
            parts++;
            sum = 0;
          }
          sum += x;
        }
        if (parts <= k) r = m;
        else l = m + 1;
      }
      return l;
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
