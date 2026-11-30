import java.util.*;

public class P185 {
    int lengthOfLIS(int[] a) {
      int[] tails = new int[a.length];
      int size = 0;
      for (int x : a) {
        int l = 0, r = size;
        while (l < r) {
          int m = (l + r) / 2;
          if (tails[m] < x) l = m + 1;
          else r = m;
        }
        tails[l] = x;
        if (l == size) size++;
      }
      return size;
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
