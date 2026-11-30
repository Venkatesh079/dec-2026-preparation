import java.util.*;

public class P076 {
    void reorderList(ListNode head) {
      if (head == null) return;
      ListNode s = head, f = head;
      while (f.next != null && f.next.next != null) {
        s = s.next;
        f = f.next.next;
      }
      ListNode b = s.next;
      s.next = null;
      ListNode prev = null;
      while (b != null) {
        ListNode next = b.next;
        b.next = prev;
        prev = b;
        b = next;
      }
      ListNode a = head;
      b = prev;
      while (b != null) {
        ListNode an = a.next, bn = b.next;
        a.next = b;
        b.next = an;
        a = an;
        b = bn;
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
