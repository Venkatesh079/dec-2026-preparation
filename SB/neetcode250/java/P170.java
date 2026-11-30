import java.util.*;

public class P170 {
    int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
      int inf = 1_000_000_000;
      int[] dist = new int[n];
      Arrays.fill(dist, inf);
      dist[src] = 0;
      for (int step = 0; step <= k; step++) {
        int[] next = dist.clone();
        for (int[] e : flights)
          if (dist[e[0]] != inf) next[e[1]] = Math.min(next[e[1]], dist[e[0]] + e[2]);
        dist = next;
      }
      return dist[dst] == inf ? -1 : dist[dst];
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
