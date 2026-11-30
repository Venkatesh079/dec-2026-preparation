import java.util.*;

public class P168 {
    int swimInWater(int[][] grid) {
      int n = grid.length;
      boolean[][] seen = new boolean[n][n];
      PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));
      q.add(new int[] {grid[0][0], 0, 0});
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      while (!q.isEmpty()) {
        int[] p = q.remove();
        int r = p[1], c = p[2];
        if (seen[r][c]) continue;
        seen[r][c] = true;
        if (r == n - 1 && c == n - 1) return p[0];
        for (int[] d : dirs) {
          int x = r + d[0], y = c + d[1];
          if (x >= 0 && y >= 0 && x < n && y < n && !seen[x][y])
            q.add(new int[] {Math.max(p[0], grid[x][y]), x, y});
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
