import java.util.*;

public class P164 {
    int minimumEffortPath(int[][] a) {
      int r = a.length, c = a[0].length;
      int[][] dist = new int[r][c];
      for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
      dist[0][0] = 0;
      PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));
      q.add(new int[] {0, 0, 0});
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      while (!q.isEmpty()) {
        int[] p = q.remove();
        int cost = p[0], x = p[1], y = p[2];
        if (cost != dist[x][y]) continue;
        if (x == r - 1 && y == c - 1) return cost;
        for (int[] d : dirs) {
          int i = x + d[0], j = y + d[1];
          if (i < 0 || j < 0 || i == r || j == c) continue;
          int next = Math.max(cost, Math.abs(a[x][y] - a[i][j]));
          if (next < dist[i][j]) {
            dist[i][j] = next;
            q.add(new int[] {next, i, j});
          }
        }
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
