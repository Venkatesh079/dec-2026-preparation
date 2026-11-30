import java.util.*;

public class P146 {
    int numIslands(char[][] a) {
      int count = 0;
      for (int r = 0; r < a.length; r++)
        for (int c = 0; c < a[0].length; c++)
          if (a[r][c] == '1') {
            count++;
            flood(a, r, c);
          }
      return count;
    }
    
    void flood(char[][] a, int r, int c) {
      if (r < 0 || c < 0 || r == a.length || c == a[0].length || a[r][c] != '1') return;
      a[r][c] = '0';
      flood(a, r + 1, c);
      flood(a, r - 1, c);
      flood(a, r, c + 1);
      flood(a, r, c - 1);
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
