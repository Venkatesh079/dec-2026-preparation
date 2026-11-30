import java.util.*;

public class P209 {
    int maxSubarraySumCircular(int[] a) {
      int hi = a[0], lo = a[0], best = a[0], worst = a[0], sum = a[0];
      for (int i = 1; i < a.length; i++) {
        hi = Math.max(a[i], hi + a[i]);
        lo = Math.min(a[i], lo + a[i]);
        best = Math.max(best, hi);
        worst = Math.min(worst, lo);
        sum += a[i];
      }
      return best < 0 ? best : Math.max(best, sum - worst);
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
