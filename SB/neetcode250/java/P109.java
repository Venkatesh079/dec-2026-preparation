import java.util.*;

public class P109 {
    class Codec {
      public String serialize(TreeNode root) {
        StringBuilder b = new StringBuilder();
        write(root, b);
        return b.toString();
      }
    
      void write(TreeNode n, StringBuilder b) {
        if (n == null) {
          b.append("#,");
          return;
        }
        b.append(n.val).append(',');
        write(n.left, b);
        write(n.right, b);
      }
    
      public TreeNode deserialize(String data) {
        return read(data.split(","), new int[] {0});
      }
    
      TreeNode read(String[] a, int[] i) {
        String s = a[i[0]++];
        if (s.equals("#")) return null;
        TreeNode n = new TreeNode(Integer.parseInt(s));
        n.left = read(a, i);
        n.right = read(a, i);
        return n;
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
