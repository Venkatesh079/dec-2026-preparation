import java.util.*;

public class P151 {
    List<List<Integer>> pacificAtlantic(int[][] a) {
      int r = a.length, c = a[0].length;
      boolean[][] p = new boolean[r][c], q = new boolean[r][c];
      for (int i = 0; i < r; i++) {
        flow(a, i, 0, p);
        flow(a, i, c - 1, q);
      }
      for (int j = 0; j < c; j++) {
        flow(a, 0, j, p);
        flow(a, r - 1, j, q);
      }
      List<List<Integer>> out = new ArrayList<>();
      for (int i = 0; i < r; i++)
        for (int j = 0; j < c; j++) if (p[i][j] && q[i][j]) out.add(List.of(i, j));
      return out;
    }
    
    void flow(int[][] a, int r, int c, boolean[][] seen) {
      if (seen[r][c]) return;
      seen[r][c] = true;
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      for (int[] d : dirs) {
        int x = r + d[0], y = c + d[1];
        if (x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y] >= a[r][c])
          flow(a, x, y, seen);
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
