import java.util.*;

public class P135 {
    boolean canPartitionKSubsets(int[] a, int k) {
      int sum = Arrays.stream(a).sum();
      if (k > a.length || sum % k != 0) return false;
      Arrays.sort(a);
      return fill(a, a.length - 1, new int[k], sum / k);
    }
    
    boolean fill(int[] a, int i, int[] buckets, int target) {
      if (i < 0) return true;
      for (int j = 0; j < buckets.length; j++) {
        if (buckets[j] + a[i] > target) continue;
        buckets[j] += a[i];
        if (fill(a, i - 1, buckets, target)) return true;
        buckets[j] -= a[i];
        if (buckets[j] == 0) break;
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
