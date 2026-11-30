import java.util.*;

public class P030 {
    List<List<Integer>> threeSum(int[] a) {
      Arrays.sort(a);
      List<List<Integer>> out = new ArrayList<>();
      for (int i = 0; i < a.length - 2; i++) {
        if (i > 0 && a[i] == a[i - 1]) continue;
        int l = i + 1, r = a.length - 1;
        while (l < r) {
          long sum = (long) a[i] + a[l] + a[r];
          if (sum < 0) l++;
          else if (sum > 0) r--;
          else {
            out.add(List.of(a[i], a[l], a[r]));
            int x = a[l], y = a[r];
            while (l < r && a[l] == x) l++;
            while (l < r && a[r] == y) r--;
          }
        }
      }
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
