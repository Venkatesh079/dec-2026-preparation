import java.util.*;

public class P108 {
    int maxPathSum(TreeNode root) {
      int[] best = {Integer.MIN_VALUE};
      gain(root, best);
      return best[0];
    }
    
    int gain(TreeNode n, int[] best) {
      if (n == null) return 0;
      int l = Math.max(0, gain(n.left, best)), r = Math.max(0, gain(n.right, best));
      best[0] = Math.max(best[0], n.val + l + r);
      return n.val + Math.max(l, r);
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
