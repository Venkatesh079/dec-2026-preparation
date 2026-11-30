import java.util.*;

public class P121 {
    int findMaximizedCapital(int k, int w, int[] profits, int[] capital) {
      int[][] p = new int[profits.length][2];
      for (int i = 0; i < p.length; i++) p[i] = new int[] {capital[i], profits[i]};
      Arrays.sort(p, Comparator.comparingInt(x -> x[0]));
      PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.reverseOrder());
      int i = 0;
      while (k-- > 0) {
        while (i < p.length && p[i][0] <= w) q.add(p[i++][1]);
        if (q.isEmpty()) break;
        w += q.remove();
      }
      return w;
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
