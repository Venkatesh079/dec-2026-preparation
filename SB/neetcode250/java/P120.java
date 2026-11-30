import java.util.*;

public class P120 {
    class MedianFinder {
      PriorityQueue<Integer> low = new PriorityQueue<>(Comparator.reverseOrder()),
          high = new PriorityQueue<>();
    
      public void addNum(int num) {
        low.add(num);
        high.add(low.remove());
        if (high.size() > low.size()) low.add(high.remove());
      }
    
      public double findMedian() {
        return low.size() > high.size()
            ? low.element()
            : ((long) low.element() + high.element()) / 2.0;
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
