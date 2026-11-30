import java.util.*;

public class P226 {
    int mostBooked(int n, int[][] meetings) {
      Arrays.sort(meetings, Comparator.comparingInt(x -> x[0]));
      PriorityQueue<Integer> free = new PriorityQueue<>();
      for (int i = 0; i < n; i++) free.add(i);
      PriorityQueue<long[]> busy =
          new PriorityQueue<>(
              (a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));
      int[] count = new int[n];
      for (int[] m : meetings) {
        while (!busy.isEmpty() && busy.peek()[0] <= m[0]) free.add((int) busy.remove()[1]);
        int room;
        long end;
        if (!free.isEmpty()) {
          room = free.remove();
          end = m[1];
        } else {
          long[] x = busy.remove();
          room = (int) x[1];
          end = x[0] + m[1] - (long) m[0];
        }
        count[room]++;
        busy.add(new long[] {end, room});
      }
      int best = 0;
      for (int i = 1; i < n; i++) if (count[i] > count[best]) best = i;
      return best;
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
