import java.util.*;

public class P162 {
    List<Integer> findMinHeightTrees(int n, int[][] edges) {
      if (n == 1) return new ArrayList<>(List.of(0));
      List<List<Integer>> g = new ArrayList<>();
      for (int i = 0; i < n; i++) g.add(new ArrayList<>());
      int[] degree = new int[n];
      for (int[] e : edges) {
        g.get(e[0]).add(e[1]);
        g.get(e[1]).add(e[0]);
        degree[e[0]]++;
        degree[e[1]]++;
      }
      Queue<Integer> q = new ArrayDeque<>();
      for (int i = 0; i < n; i++) if (degree[i] == 1) q.add(i);
      while (n > 2) {
        int count = q.size();
        n -= count;
        while (count-- > 0) {
          int x = q.remove();
          for (int y : g.get(x)) if (--degree[y] == 1) q.add(y);
        }
      }
      return new ArrayList<>(q);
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
