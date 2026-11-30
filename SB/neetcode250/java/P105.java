import java.util.*;

public class P105 {
    TreeNode buildTree(int[] preorder, int[] inorder) {
      Map<Integer, Integer> pos = new HashMap<>();
      for (int i = 0; i < inorder.length; i++) pos.put(inorder[i], i);
      return build(preorder, new int[] {0}, pos, 0, inorder.length);
    }
    
    TreeNode build(int[] pre, int[] index, Map<Integer, Integer> pos, int l, int r) {
      if (l >= r) return null;
      TreeNode n = new TreeNode(pre[index[0]++]);
      int m = pos.get(n.val);
      n.left = build(pre, index, pos, l, m);
      n.right = build(pre, index, pos, m + 1, r);
      return n;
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
