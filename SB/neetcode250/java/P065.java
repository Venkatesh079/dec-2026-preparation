import java.util.*;

public class P065 {
    int shipWithinDays(int[] weights, int days) {
      int l = 0, r = 0;
      for (int w : weights) {
        l = Math.max(l, w);
        r += w;
      }
      while (l < r) {
        int m = l + (r - l) / 2, used = 1, load = 0;
        for (int w : weights) {
          if (load + w > m) {
            used++;
            load = 0;
          }
          load += w;
        }
        if (used <= days) r = m;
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
