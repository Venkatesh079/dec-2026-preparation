import java.util.*;

public class P082 {
    class MyCircularQueue {
      int[] a;
      int head, size;
    
      public MyCircularQueue(int k) {
        a = new int[k];
      }
    
      public boolean enQueue(int value) {
        if (isFull()) return false;
        a[(head + size) % a.length] = value;
        size++;
        return true;
      }
    
      public boolean deQueue() {
        if (isEmpty()) return false;
        head = (head + 1) % a.length;
        size--;
        return true;
      }
    
      public int Front() {
        return isEmpty() ? -1 : a[head];
      }
    
      public int Rear() {
        return isEmpty() ? -1 : a[(head + size - 1) % a.length];
      }
    
      public boolean isEmpty() {
        return size == 0;
      }
    
      public boolean isFull() {
        return size == a.length;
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
