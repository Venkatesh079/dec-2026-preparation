import java.util.*;

public class P011 {
    int[] sortArray(int[] a) {
      mergeSort(a, new int[a.length], 0, a.length);
      return a;
    }
    
    void mergeSort(int[] a, int[] b, int l, int r) {
      if (r - l < 2) return;
      int m = (l + r) >>> 1;
      mergeSort(a, b, l, m);
      mergeSort(a, b, m, r);
      int i = l, j = m, k = l;
      while (i < m || j < r) b[k++] = (j == r || (i < m && a[i] <= a[j])) ? a[i++] : a[j++];
      System.arraycopy(b, l, a, l, r - l);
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
