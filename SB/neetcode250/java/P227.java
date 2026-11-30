import java.util.*;

public class P227 {
    int[] minInterval(int[][] intervals, int[] queries) {
      Arrays.sort(intervals, Comparator.comparingInt(x -> x[0]));
      Integer[] order = new Integer[queries.length];
      for (int i = 0; i < order.length; i++) order[i] = i;
      Arrays.sort(order, Comparator.comparingInt(i -> queries[i]));
      int[] out = new int[queries.length];
      PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));
      int i = 0;
      for (int index : order) {
        int x = queries[index];
        while (i < intervals.length && intervals[i][0] <= x) {
          int[] e = intervals[i++];
          q.add(new int[] {e[1] - e[0] + 1, e[1]});
        }
        while (!q.isEmpty() && q.peek()[1] < x) q.remove();
        out[index] = q.isEmpty() ? -1 : q.peek()[0];
      }
      return out;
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
