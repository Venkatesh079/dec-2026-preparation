import java.util.*;

public class P039 {
    int characterReplacement(String s, int k) {
      int[] f = new int[26];
      int l = 0, best = 0;
      for (int r = 0; r < s.length(); r++) {
        f[s.charAt(r) - 'A']++;
        while (r - l + 1 - Arrays.stream(f).max().orElse(0) > k) f[s.charAt(l++) - 'A']--;
        best = Math.max(best, r - l + 1);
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
