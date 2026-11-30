import java.util.*;

public class P248 {
    int reverse(int x) {
      int out = 0;
      while (x != 0) {
        int d = x % 10;
        x /= 10;
        if (out > Integer.MAX_VALUE / 10 || (out == Integer.MAX_VALUE / 10 && d > 7)) return 0;
        if (out < Integer.MIN_VALUE / 10 || (out == Integer.MIN_VALUE / 10 && d < -8)) return 0;
        out = out * 10 + d;
      }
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
