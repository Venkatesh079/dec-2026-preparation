import java.util.*;

public class P149 {
    void wallsAndGates(int[][] rooms) {
      Queue<int[]> q = new ArrayDeque<>();
      for (int r = 0; r < rooms.length; r++)
        for (int c = 0; c < rooms[0].length; c++) if (rooms[r][c] == 0) q.add(new int[] {r, c});
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      while (!q.isEmpty()) {
        int[] p = q.remove();
        for (int[] d : dirs) {
          int r = p[0] + d[0], c = p[1] + d[1];
          if (r >= 0
              && c >= 0
              && r < rooms.length
              && c < rooms[0].length
              && rooms[r][c] == Integer.MAX_VALUE) {
            rooms[r][c] = rooms[p[0]][p[1]] + 1;
            q.add(new int[] {r, c});
          }
        }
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
