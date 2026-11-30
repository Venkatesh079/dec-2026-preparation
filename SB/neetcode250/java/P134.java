import java.util.*;

public class P134 {
    boolean makesquare(int[] a) {
      int sum = Arrays.stream(a).sum();
      if (sum % 4 != 0) return false;
      Arrays.sort(a);
      return fill(a, a.length - 1, new int[4], sum / 4);
    }
    
    boolean fill(int[] a, int i, int[] sides, int target) {
      if (i < 0) return true;
      for (int j = 0; j < 4; j++) {
        if (sides[j] + a[i] > target) continue;
        sides[j] += a[i];
        if (fill(a, i - 1, sides, target)) return true;
        sides[j] -= a[i];
        if (sides[j] == 0) break;
      }
      return false;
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
