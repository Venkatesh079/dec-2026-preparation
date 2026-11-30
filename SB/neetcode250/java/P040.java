import java.util.*;

public class P040 {
    boolean checkInclusion(String p, String s) {
      int m = p.length();
      if (m > s.length()) return false;
      int[] a = new int[26], b = new int[26];
      for (char c : p.toCharArray()) a[c - 'a']++;
      for (int i = 0; i < s.length(); i++) {
        b[s.charAt(i) - 'a']++;
        if (i >= m) b[s.charAt(i - m) - 'a']--;
        if (i >= m - 1 && Arrays.equals(a, b)) return true;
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
