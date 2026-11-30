import java.util.*;

public class P128 {
    List<List<Integer>> subsetsWithDup(int[] a) {
      Arrays.sort(a);
      List<List<Integer>> out = new ArrayList<>();
      sub(a, 0, new ArrayList<>(), out);
      return out;
    }
    
    void sub(int[] a, int start, List<Integer> p, List<List<Integer>> out) {
      out.add(new ArrayList<>(p));
      for (int i = start; i < a.length; i++) {
        if (i > start && a[i] == a[i - 1]) continue;
        p.add(a[i]);
        sub(a, i + 1, p, out);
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
