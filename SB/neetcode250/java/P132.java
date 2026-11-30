import java.util.*;

public class P132 {
    List<List<String>> partition(String s) {
      List<List<String>> out = new ArrayList<>();
      parts(s, 0, new ArrayList<>(), out);
      return out;
    }
    
    void parts(String s, int start, List<String> p, List<List<String>> out) {
      if (start == s.length()) {
        out.add(new ArrayList<>(p));
        return;
      }
      for (int end = start; end < s.length(); end++) {
        int l = start, r = end;
        while (l < r && s.charAt(l) == s.charAt(r)) {
          l++;
          r--;
        }
        if (l < r) continue;
        p.add(s.substring(start, end + 1));
        parts(s, end + 1, p, out);
        p.remove(p.size() - 1);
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
