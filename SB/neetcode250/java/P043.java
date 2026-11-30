import java.util.*;

public class P043 {
    String minWindow(String s, String t) {
      if (t.isEmpty()) return "";
      int[] need = new int[128];
      for (char c : t.toCharArray()) need[c]++;
      int missing = t.length(), l = 0, start = 0, best = Integer.MAX_VALUE;
      for (int r = 0; r < s.length(); r++) {
        if (need[s.charAt(r)]-- > 0) missing--;
        while (missing == 0) {
          if (r - l + 1 < best) {
            best = r - l + 1;
            start = l;
          }
          if (++need[s.charAt(l++)] > 0) missing++;
        }
      }
      return best == Integer.MAX_VALUE ? "" : s.substring(start, start + best);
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
