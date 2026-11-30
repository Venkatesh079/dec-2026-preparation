import java.util.*;

public class P230 {
    ListNode insertGreatestCommonDivisors(ListNode head) {
      for (ListNode p = head; p != null && p.next != null; ) {
        ListNode next = p.next;
        int a = p.val, b = next.val;
        while (b != 0) {
          int t = a % b;
          a = b;
          b = t;
        }
        p.next = new ListNode(a);
        p.next.next = next;
        p = next;
      }
      return head;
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
