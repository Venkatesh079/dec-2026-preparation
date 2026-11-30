import java.util.*;

public class P118 {
    String longestDiverseString(int a, int b, int c) {
      PriorityQueue<int[]> q = new PriorityQueue<>((x, y) -> Integer.compare(y[1], x[1]));
      int[] counts = {a, b, c};
      for (int i = 0; i < 3; i++) if (counts[i] > 0) q.add(new int[] {i, counts[i]});
      StringBuilder out = new StringBuilder();
      while (!q.isEmpty()) {
        int[] x = q.remove();
        int n = out.length();
        if (n >= 2 && out.charAt(n - 1) == 'a' + x[0] && out.charAt(n - 2) == 'a' + x[0]) {
          if (q.isEmpty()) break;
          int[] y = q.remove();
          out.append((char) ('a' + y[0]));
          if (--y[1] > 0) q.add(y);
          q.add(x);
        } else {
          out.append((char) ('a' + x[0]));
          if (--x[1] > 0) q.add(x);
        }
      }
      return out.toString();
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
