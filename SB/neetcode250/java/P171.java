import java.util.*;

public class P171 {
    List<List<Integer>> findCriticalAndPseudoCriticalEdges(int n, int[][] edges) {
      int[][] a = new int[edges.length][4];
      for (int i = 0; i < a.length; i++) a[i] = new int[] {edges[i][0], edges[i][1], edges[i][2], i};
      Arrays.sort(a, Comparator.comparingInt(x -> x[2]));
      long base = mst(n, a, -1, -1);
      List<Integer> critical = new ArrayList<>(), pseudo = new ArrayList<>();
      for (int i = 0; i < a.length; i++) {
        if (mst(n, a, i, -1) > base) critical.add(a[i][3]);
        else if (mst(n, a, -1, i) == base) pseudo.add(a[i][3]);
      }
      return List.of(critical, pseudo);
    }
    
    long mst(int n, int[][] a, int skip, int force) {
      DSU d = new DSU(n);
      long sum = 0;
      int count = 0;
      if (force >= 0) {
        int[] e = a[force];
        if (d.union(e[0], e[1])) {
          sum += e[2];
          count++;
        }
      }
      for (int i = 0; i < a.length; i++)
        if (i != skip && i != force && d.union(a[i][0], a[i][1])) {
          sum += a[i][2];
          count++;
        }
      return count == n - 1 ? sum : Long.MAX_VALUE;
    }
    
    static class DSU {
      int[] p, size;
    
      DSU(int n) {
        p = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
          p[i] = i;
          size[i] = 1;
        }
      }
    
      int find(int x) {
        while (x != p[x]) {
          p[x] = p[p[x]];
          x = p[x];
        }
        return x;
      }
    
      boolean union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) {
          int t = a;
          a = b;
          b = t;
        }
        p[b] = a;
        size[a] += size[b];
        return true;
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
