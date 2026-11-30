import java.util.*;

public class P045 {
    int calPoints(String[] ops) {
      List<Integer> s = new ArrayList<>();
      for (String op : ops) {
        int n = s.size();
        switch (op) {
          case "C":
            s.remove(n - 1);
            break;
          case "D":
            s.add(2 * s.get(n - 1));
            break;
          case "+":
            s.add(s.get(n - 1) + s.get(n - 2));
            break;
          default:
            s.add(Integer.parseInt(op));
        }
      }
      return s.stream().mapToInt(Integer::intValue).sum();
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
