import java.util.*;

public class P210 {
    int maxTurbulenceSize(int[] a) {
      int up = 1, down = 1, best = 1;
      for (int i = 1; i < a.length; i++) {
        if (a[i] > a[i - 1]) {
          up = down + 1;
          down = 1;
        } else if (a[i] < a[i - 1]) {
          down = up + 1;
          up = 1;
        } else up = down = 1;
        best = Math.max(best, Math.max(up, down));
      }
      return best;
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
