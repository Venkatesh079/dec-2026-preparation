import java.util.*;

public class P161 {
    double[] calcEquation(List<List<String>> equations, double[] values, List<List<String>> queries) {
      Map<String, Map<String, Double>> g = new HashMap<>();
      for (int i = 0; i < values.length; i++) {
        String a = equations.get(i).get(0), b = equations.get(i).get(1);
        g.computeIfAbsent(a, k -> new HashMap<>()).put(b, values[i]);
        g.computeIfAbsent(b, k -> new HashMap<>()).put(a, 1 / values[i]);
      }
      double[] out = new double[queries.size()];
      for (int i = 0; i < out.length; i++)
        out[i] = ratio(g, queries.get(i).get(0), queries.get(i).get(1), new HashSet<>());
      return out;
    }
    
    double ratio(Map<String, Map<String, Double>> g, String a, String b, Set<String> seen) {
      if (!g.containsKey(a) || !g.containsKey(b) || !seen.add(a)) return -1;
      if (a.equals(b)) return 1;
      for (Map.Entry<String, Double> e : g.get(a).entrySet()) {
        double tail = ratio(g, e.getKey(), b, seen);
        if (tail != -1) return e.getValue() * tail;
      }
      return -1;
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
