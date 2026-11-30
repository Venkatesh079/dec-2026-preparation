import java.util.*;

public class P032 {
    void rotate(int[] a, int k) {
      if (a.length == 0) return;
      k %= a.length;
      rev(a, 0, a.length - 1);
      rev(a, 0, k - 1);
      rev(a, k, a.length - 1);
    }
    
    void rev(int[] a, int l, int r) {
      while (l < r) {
        int t = a[l];
        a[l++] = a[r];
        a[r--] = t;
      }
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
