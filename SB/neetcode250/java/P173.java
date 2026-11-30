import java.util.*;

public class P173 {
    boolean canTraverseAllPairs(int[] nums) {
      if (nums.length == 1) return true;
      DSU d = new DSU(nums.length);
      Map<Integer, Integer> owner = new HashMap<>();
      for (int i = 0; i < nums.length; i++) {
        int x = nums[i];
        if (x == 1) return false;
        for (int p = 2; p <= x / p; p++)
          if (x % p == 0) {
            Integer prev = owner.putIfAbsent(p, i);
            if (prev != null) d.union(i, prev);
            while (x % p == 0) x /= p;
          }
        if (x > 1) {
          Integer prev = owner.putIfAbsent(x, i);
          if (prev != null) d.union(i, prev);
        }
      }
      for (int i = 1; i < nums.length; i++) if (d.find(i) != d.find(0)) return false;
      return true;
    }
    
    static class DSU {
      int[] p, size;
    
      DSU(int n) {
        p = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
          p[i] = i;
          size[i] = 1;
        }
      }
    
      int find(int x) {
        while (x != p[x]) {
          p[x] = p[p[x]];
          x = p[x];
        }
        return x;
      }
    
      boolean union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) {
          int t = a;
          a = b;
          b = t;
        }
        p[b] = a;
        size[a] += size[b];
        return true;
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
