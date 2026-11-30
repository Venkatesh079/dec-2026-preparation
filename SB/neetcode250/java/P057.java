import java.util.*;

public class P057 {
    class FreqStack {
      Map<Integer, Integer> freq = new HashMap<>();
      Map<Integer, Deque<Integer>> groups = new HashMap<>();
      int max;
    
      public void push(int x) {
        int f = freq.merge(x, 1, Integer::sum);
        max = Math.max(max, f);
        groups.computeIfAbsent(f, k -> new ArrayDeque<>()).push(x);
      }
    
      public int pop() {
        Deque<Integer> q = groups.get(max);
        int x = q.pop();
        freq.put(x, freq.get(x) - 1);
        if (q.isEmpty()) max--;
        return x;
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
