import java.util.*;

public class P119 {
    boolean carPooling(int[][] trips, int capacity) {
      TreeMap<Integer, Integer> changes = new TreeMap<>();
      for (int[] t : trips) {
        changes.merge(t[1], t[0], Integer::sum);
        changes.merge(t[2], -t[0], Integer::sum);
      }
      int load = 0;
      for (int d : changes.values()) {
        load += d;
        if (load > capacity) return false;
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
