import java.util.*;

public class P129 {
    List<List<Integer>> permuteUnique(int[] a) {
      Arrays.sort(a);
      List<List<Integer>> out = new ArrayList<>();
      perm(a, new boolean[a.length], new ArrayList<>(), out);
      return out;
    }
    
    void perm(int[] a, boolean[] used, List<Integer> p, List<List<Integer>> out) {
      if (p.size() == a.length) {
        out.add(new ArrayList<>(p));
        return;
      }
      for (int i = 0; i < a.length; i++) {
        if (used[i] || (i > 0 && a[i] == a[i - 1] && !used[i - 1])) continue;
        used[i] = true;
        p.add(a[i]);
        perm(a, used, p, out);
        p.remove(p.size() - 1);
        used[i] = false;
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
