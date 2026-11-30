import java.util.*;

public class P154 {
    boolean canFinish(int numCourses, int[][] prerequisites) {
      return order(numCourses, prerequisites).length == numCourses;
    }
    
    int[] order(int n, int[][] edges) {
      List<List<Integer>> g = new ArrayList<>();
      for (int i = 0; i < n; i++) g.add(new ArrayList<>());
      int[] in = new int[n];
      for (int[] e : edges) {
        g.get(e[1]).add(e[0]);
        in[e[0]]++;
      }
      Queue<Integer> q = new ArrayDeque<>();
      for (int i = 0; i < n; i++) if (in[i] == 0) q.add(i);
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
