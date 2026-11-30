import java.util.*;

public class P167 {
    int minCostConnectPoints(int[][] points) {
      int n = points.length, total = 0;
      int[] best = new int[n];
      Arrays.fill(best, Integer.MAX_VALUE);
      best[0] = 0;
      boolean[] used = new boolean[n];
      for (int step = 0; step < n; step++) {
        int x = -1;
        for (int i = 0; i < n; i++) if (!used[i] && (x == -1 || best[i] < best[x])) x = i;
        used[x] = true;
        total += best[x];
        for (int y = 0; y < n; y++)
          if (!used[y])
            best[y] =
                Math.min(
                    best[y],
                    Math.abs(points[x][0] - points[y][0]) + Math.abs(points[x][1] - points[y][1]));
      }
      return total;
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
