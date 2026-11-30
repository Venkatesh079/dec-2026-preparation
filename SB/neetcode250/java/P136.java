import java.util.*;

public class P136 {
    List<List<String>> solveNQueens(int n) {
      List<List<String>> out = new ArrayList<>();
      char[][] b = new char[n][n];
      for (char[] row : b) Arrays.fill(row, '.');
      queens(0, b, new boolean[n], new boolean[2 * n], new boolean[2 * n], out);
      return out;
    }
    
    void queens(
        int r, char[][] b, boolean[] cols, boolean[] d1, boolean[] d2, List<List<String>> out) {
      int n = b.length;
      if (r == n) {
        List<String> board = new ArrayList<>();
        for (char[] row : b) board.add(new String(row));
        out.add(board);
        return;
      }
      for (int c = 0; c < n; c++) {
        int x = r - c + n, y = r + c;
        if (cols[c] || d1[x] || d2[y]) continue;
        cols[c] = d1[x] = d2[y] = true;
        b[r][c] = 'Q';
        queens(r + 1, b, cols, d1, d2, out);
        b[r][c] = '.';
        cols[c] = d1[x] = d2[y] = false;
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
