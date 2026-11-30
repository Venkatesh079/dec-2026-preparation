import java.util.*;

public class P215 {
    boolean isNStraightHand(int[] hand, int groupSize) {
      if (hand.length % groupSize != 0) return false;
      TreeMap<Integer, Integer> f = new TreeMap<>();
      for (int x : hand) f.merge(x, 1, Integer::sum);
      while (!f.isEmpty()) {
        int start = f.firstKey();
        for (int j = 0; j < groupSize; j++) {
          int x = start + j, count = f.getOrDefault(x, 0);
          if (count == 0) return false;
          if (count == 1) f.remove(x);
          else f.put(x, count - 1);
        }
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
