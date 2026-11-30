import java.util.*;

public class P172 {
    int[][] buildMatrix(int k, int[][] rowConditions, int[][] colConditions) {
      int[] rows = topo(k, rowConditions), cols = topo(k, colConditions);
      if (rows.length == 0 || cols.length == 0) return new int[0][0];
      int[] rp = new int[k + 1], cp = new int[k + 1];
      for (int i = 0; i < k; i++) {
        rp[rows[i]] = i;
        cp[cols[i]] = i;
      }
      int[][] out = new int[k][k];
      for (int x = 1; x <= k; x++) out[rp[x]][cp[x]] = x;
      return out;
    }
    
    int[] topo(int n, int[][] edges) {
      List<List<Integer>> g = new ArrayList<>();
      for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
      int[] in = new int[n + 1];
      for (int[] e : edges) {
        g.get(e[0]).add(e[1]);
        in[e[1]]++;
      }
      Queue<Integer> q = new ArrayDeque<>();
      for (int i = 1; i <= n; i++) if (in[i] == 0) q.add(i);
      int[] out = new int[n];
      int k = 0;
      while (!q.isEmpty()) {
        int x = q.remove();
        out[k++] = x;
        for (int y : g.get(x)) if (--in[y] == 0) q.add(y);
      }
      return k == n ? out : new int[0];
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
