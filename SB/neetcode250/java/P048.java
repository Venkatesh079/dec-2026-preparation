import java.util.*;

public class P048 {
    class MyQueue {
      Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
    
      void prepare() {
        if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop());
      }
    
      public void push(int x) {
        in.push(x);
      }
    
      public int pop() {
        prepare();
        return out.pop();
      }
    
      public int peek() {
        prepare();
        return out.element();
      }
    
      public boolean empty() {
        return in.isEmpty() && out.isEmpty();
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
