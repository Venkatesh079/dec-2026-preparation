import java.util.*;

public class P150 {
    int orangesRotting(int[][] a) {
      Queue<int[]> q = new ArrayDeque<>();
      int fresh = 0, time = 0;
      for (int r = 0; r < a.length; r++)
        for (int c = 0; c < a[0].length; c++) {
          if (a[r][c] == 2) q.add(new int[] {r, c});
          if (a[r][c] == 1) fresh++;
        }
      int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      while (fresh > 0 && !q.isEmpty()) {
        for (int k = q.size(); k > 0; k--) {
          int[] p = q.remove();
          for (int[] d : dirs) {
            int r = p[0] + d[0], c = p[1] + d[1];
            if (r >= 0 && c >= 0 && r < a.length && c < a[0].length && a[r][c] == 1) {
              a[r][c] = 2;
              fresh--;
              q.add(new int[] {r, c});
            }
          }
        }
        time++;
      }
      return fresh == 0 ? time : -1;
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
