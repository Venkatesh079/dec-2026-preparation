import java.util.*;

public class P072 {
    int findInMountainArray(int target, MountainArray a) {
      int l = 0, r = a.length() - 1;
      while (l < r) {
        int m = (l + r) / 2;
        if (a.get(m) < a.get(m + 1)) l = m + 1;
        else r = m;
      }
      int peak = l, ans = mountSearch(a, target, 0, peak, true);
      return ans != -1 ? ans : mountSearch(a, target, peak + 1, a.length() - 1, false);
    }
    
    int mountSearch(MountainArray a, int t, int l, int r, boolean asc) {
      while (l <= r) {
        int m = (l + r) / 2, v = a.get(m);
        if (v == t) return m;
        if ((v < t) == asc) l = m + 1;
        else r = m - 1;
      }
      return -1;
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
