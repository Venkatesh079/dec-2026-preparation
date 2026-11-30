import java.util.*;

public class P183 {
    int maxProduct(int[] a) {
      int high = a[0], low = a[0], best = a[0];
      for (int i = 1; i < a.length; i++) {
        int x = a[i], h = high, l = low;
        high = Math.max(x, Math.max(x * h, x * l));
        low = Math.min(x, Math.min(x * h, x * l));
        best = Math.max(best, high);
      }
      return best;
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
