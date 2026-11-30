import java.util.*;

public class P178 {
    int rob(int[] nums) {
      if (nums.length == 1) return nums[0];
      return Math.max(range(nums, 0, nums.length - 1), range(nums, 1, nums.length));
    }
    
    int range(int[] a, int l, int r) {
      int prev = 0, best = 0;
      for (int i = l; i < r; i++) {
        int next = Math.max(best, prev + a[i]);
        prev = best;
        best = next;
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
