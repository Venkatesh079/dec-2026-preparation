import java.util.*;

public class P056 {
    String decodeString(String s) {
      Deque<Integer> counts = new ArrayDeque<>();
      Deque<StringBuilder> prefixes = new ArrayDeque<>();
      StringBuilder cur = new StringBuilder();
      int k = 0;
      for (char c : s.toCharArray()) {
        if (Character.isDigit(c)) k = k * 10 + c - '0';
        else if (c == '[') {
          counts.push(k);
          prefixes.push(cur);
          k = 0;
          cur = new StringBuilder();
        } else if (c == ']') {
          String part = cur.toString();
          cur = prefixes.pop();
          int times = counts.pop();
          while (times-- > 0) cur.append(part);
        } else cur.append(c);
      }
      return cur.toString();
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
