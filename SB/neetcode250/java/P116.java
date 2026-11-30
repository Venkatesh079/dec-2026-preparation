import java.util.*;

public class P116 {
    int[] getOrder(int[][] tasks) {
      int n = tasks.length;
      int[][] a = new int[n][3];
      for (int i = 0; i < n; i++) a[i] = new int[] {tasks[i][0], tasks[i][1], i};
      Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
      PriorityQueue<int[]> q =
          new PriorityQueue<>(
              (x, y) -> x[1] != y[1] ? Integer.compare(x[1], y[1]) : Integer.compare(x[2], y[2]));
      int i = 0, w = 0;
      long time = 0;
      int[] out = new int[n];
      while (w < n) {
        if (q.isEmpty()) time = Math.max(time, a[i][0]);
        while (i < n && a[i][0] <= time) q.add(a[i++]);
        int[] x = q.remove();
        time += x[1];
        out[w++] = x[2];
      }
      return out;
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
