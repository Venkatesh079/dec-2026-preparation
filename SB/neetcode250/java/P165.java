import java.util.*;

public class P165 {
    int networkDelayTime(int[][] times, int n, int k) {
      List<List<int[]>> g = new ArrayList<>();
      for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
      for (int[] e : times) g.get(e[0]).add(new int[] {e[1], e[2]});
      int[] dist = new int[n + 1];
      Arrays.fill(dist, Integer.MAX_VALUE);
      dist[k] = 0;
      PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[1]));
      q.add(new int[] {k, 0});
      while (!q.isEmpty()) {
        int[] p = q.remove();
        if (p[1] != dist[p[0]]) continue;
        for (int[] e : g.get(p[0]))
          if (p[1] + e[1] < dist[e[0]]) {
            dist[e[0]] = p[1] + e[1];
            q.add(new int[] {e[0], dist[e[0]]});
          }
      }
      int ans = 0;
      for (int i = 1; i <= n; i++) {
        if (dist[i] == Integer.MAX_VALUE) return -1;
        ans = Math.max(ans, dist[i]);
      }
      return ans;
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
