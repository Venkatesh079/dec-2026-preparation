import java.util.*;

public class P017 {
    boolean isValidSudoku(char[][] b) {
      boolean[][] rows = new boolean[9][9], cols = new boolean[9][9], boxes = new boolean[9][9];
      for (int r = 0; r < 9; r++)
        for (int c = 0; c < 9; c++)
          if (b[r][c] != '.') {
            int d = b[r][c] - '1', box = r / 3 * 3 + c / 3;
            if (rows[r][d] || cols[c][d] || boxes[box][d]) return false;
            rows[r][d] = cols[c][d] = boxes[box][d] = true;
          }
      return true;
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
