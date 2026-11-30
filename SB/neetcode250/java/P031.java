import java.util.*;

public class P031 {
    List<List<Integer>> fourSum(int[] a, int target) {
      Arrays.sort(a);
      List<List<Integer>> out = new ArrayList<>();
      int n = a.length;
      for (int i = 0; i < n - 3; i++) {
        if (i > 0 && a[i] == a[i - 1]) continue;
        for (int j = i + 1; j < n - 2; j++) {
          if (j > i + 1 && a[j] == a[j - 1]) continue;
          int l = j + 1, r = n - 1;
          while (l < r) {
            long s = (long) a[i] + a[j] + a[l] + a[r];
            if (s < target) l++;
            else if (s > target) r--;
            else {
              out.add(List.of(a[i], a[j], a[l], a[r]));
              int x = a[l], y = a[r];
              while (l < r && a[l] == x) l++;
              while (l < r && a[r] == y) r--;
            }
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
