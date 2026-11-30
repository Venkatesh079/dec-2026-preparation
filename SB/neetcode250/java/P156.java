import java.util.*;

public class P156 {
    boolean validTree(int n, int[][] edges) {
      if (edges.length != n - 1) return false;
      DSU d = new DSU(n);
      for (int[] e : edges) if (!d.union(e[0], e[1])) return false;
      return true;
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
