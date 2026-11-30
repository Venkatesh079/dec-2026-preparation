import java.util.*;

public class P081 {
    ListNode reverseBetween(ListNode head, int left, int right) {
      ListNode d = new ListNode(0);
      d.next = head;
      ListNode p = d;
      for (int i = 1; i < left; i++) p = p.next;
      ListNode tail = p.next;
      for (int i = 0; i < right - left; i++) {
        ListNode x = tail.next;
        tail.next = x.next;
        x.next = p.next;
        p.next = x;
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
