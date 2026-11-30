import java.util.*;

public class P130 {
    List<String> generateParenthesis(int n) {
      List<String> out = new ArrayList<>();
      gen(n, 0, 0, new StringBuilder(), out);
      return out;
    }
    
    void gen(int n, int open, int close, StringBuilder p, List<String> out) {
      if (p.length() == 2 * n) {
        out.add(p.toString());
        return;
      }
      if (open < n) {
        p.append('(');
        gen(n, open + 1, close, p, out);
        p.setLength(p.length() - 1);
      }
      if (close < open) {
        p.append(')');
        gen(n, open, close + 1, p, out);
        p.setLength(p.length() - 1);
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
