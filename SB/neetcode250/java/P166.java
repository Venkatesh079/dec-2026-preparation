import java.util.*;

public class P166 {
    List<String> findItinerary(List<List<String>> tickets) {
      Map<String, PriorityQueue<String>> g = new HashMap<>();
      for (List<String> t : tickets)
        g.computeIfAbsent(t.get(0), k -> new PriorityQueue<>()).add(t.get(1));
      LinkedList<String> out = new LinkedList<>();
      visit("JFK", g, out);
      return out;
    }
    
    void visit(String x, Map<String, PriorityQueue<String>> g, LinkedList<String> out) {
      PriorityQueue<String> q = g.get(x);
      while (q != null && !q.isEmpty()) visit(q.remove(), g, out);
      out.addFirst(x);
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
