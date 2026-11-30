import java.util.*;

public class P079 {
    ListNode addTwoNumbers(ListNode a, ListNode b) {
      ListNode d = new ListNode(0), t = d;
      int carry = 0;
      while (a != null || b != null || carry != 0) {
        int s = carry;
        if (a != null) {
          s += a.val;
          a = a.next;
        }
        if (b != null) {
          s += b.val;
          b = b.next;
        }
        t.next = new ListNode(s % 10);
        t = t.next;
        carry = s / 10;
      }
      return d.next;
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
