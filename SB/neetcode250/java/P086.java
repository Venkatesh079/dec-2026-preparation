import java.util.*;

public class P086 {
    ListNode reverseKGroup(ListNode head, int k) {
      ListNode d = new ListNode(0);
      d.next = head;
      ListNode before = d;
      while (true) {
        ListNode end = before;
        for (int i = 0; i < k && end != null; i++) end = end.next;
        if (end == null) break;
        ListNode after = end.next, p = after, cur = before.next, old = cur;
        while (cur != after) {
          ListNode next = cur.next;
          cur.next = p;
          p = cur;
          cur = next;
        }
        before.next = end;
        before = old;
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
