import java.util.*;

public class P020 {
    List<Integer> majorityElement(int[] a) {
      int x = 0, y = 1, cx = 0, cy = 0;
      for (int v : a) {
        if (v == x) cx++;
        else if (v == y) cy++;
        else if (cx == 0) {
          x = v;
          cx = 1;
        } else if (cy == 0) {
          y = v;
          cy = 1;
        } else {
          cx--;
          cy--;
        }
      }
      cx = cy = 0;
      for (int v : a) {
        if (v == x) cx++;
        else if (v == y) cy++;
      }
      List<Integer> out = new ArrayList<>();
      if (cx > a.length / 3) out.add(x);
      if (cy > a.length / 3) out.add(y);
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
