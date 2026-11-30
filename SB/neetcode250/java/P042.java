import java.util.*;

public class P042 {
    List<Integer> findClosestElements(int[] a, int k, int x) {
      int l = 0, r = a.length - k;
      while (l < r) {
        int m = (l + r) >>> 1;
        if ((long) x - a[m] > (long) a[m + k] - x) l = m + 1;
        else r = m;
      }
      List<Integer> out = new ArrayList<>();
      for (int i = l; i < l + k; i++) out.add(a[i]);
      return out;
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
