import java.util.*;

public class P071 {
    double findMedianSortedArrays(int[] a, int[] b) {
      if (a.length > b.length) return findMedianSortedArrays(b, a);
      int m = a.length, n = b.length, l = 0, r = m;
      while (l <= r) {
        int i = (l + r) / 2, j = (m + n + 1) / 2 - i;
        int al = i == 0 ? Integer.MIN_VALUE : a[i - 1], ar = i == m ? Integer.MAX_VALUE : a[i];
        int bl = j == 0 ? Integer.MIN_VALUE : b[j - 1], br = j == n ? Integer.MAX_VALUE : b[j];
        if (al <= br && bl <= ar)
          return (m + n) % 2 == 1
              ? Math.max(al, bl)
              : ((long) Math.max(al, bl) + Math.min(ar, br)) / 2.0;
        if (al > br) r = i - 1;
        else l = i + 1;
      }
      throw new IllegalArgumentException();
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
