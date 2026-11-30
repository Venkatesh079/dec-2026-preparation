import java.util.*;

public class P047 {
    class MyStack {
      Queue<Integer> q = new ArrayDeque<>();
    
      public void push(int x) {
        q.add(x);
        for (int i = 1, n = q.size(); i < n; i++) q.add(q.remove());
      }
    
      public int pop() {
        return q.remove();
      }
    
      public int top() {
        return q.element();
      }
    
      public boolean empty() {
        return q.isEmpty();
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
