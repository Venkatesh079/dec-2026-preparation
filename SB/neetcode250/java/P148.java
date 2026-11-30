import java.util.*;

public class P148 {
    Node cloneGraph(Node node) {
      return clone(node, new IdentityHashMap<>());
    }
    
    Node clone(Node n, Map<Node, Node> map) {
      if (n == null) return null;
      if (map.containsKey(n)) return map.get(n);
      Node copy = new Node(n.val);
      map.put(n, copy);
      for (Node x : n.neighbors) copy.neighbors.add(clone(x, map));
      return copy;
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
