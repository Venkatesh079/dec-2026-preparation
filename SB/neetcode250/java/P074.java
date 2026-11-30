import java.util.*;

public class P074 {
    ListNode mergeTwoLists(ListNode a, ListNode b) {
      ListNode d = new ListNode(0), t = d;
      while (a != null && b != null) {
        if (a.val <= b.val) {
          t.next = a;
          a = a.next;
        } else {
          t.next = b;
          b = b.next;
        }
        t = t.next;
      }
      t.next = a != null ? a : b;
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
