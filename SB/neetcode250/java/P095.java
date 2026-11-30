import java.util.*;

public class P095 {
    boolean isSubtree(TreeNode root, TreeNode sub) {
      if (sub == null) return true;
      if (root == null) return false;
      return same(root, sub) || isSubtree(root.left, sub) || isSubtree(root.right, sub);
    }
    
    boolean same(TreeNode a, TreeNode b) {
      if (a == null || b == null) return a == b;
      return a.val == b.val && same(a.left, b.left) && same(a.right, b.right);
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
