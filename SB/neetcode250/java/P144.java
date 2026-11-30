import java.util.*;

public class P144 {
    boolean isAlienSorted(String[] words, String order) {
      int[] rank = new int[26];
      for (int i = 0; i < 26; i++) rank[order.charAt(i) - 'a'] = i;
      for (int i = 1; i < words.length; i++) {
        String a = words[i - 1], b = words[i];
        int j = 0;
        while (j < Math.min(a.length(), b.length()) && a.charAt(j) == b.charAt(j)) j++;
        if (j == Math.min(a.length(), b.length())) {
          if (a.length() > b.length()) return false;
        } else if (rank[a.charAt(j) - 'a'] > rank[b.charAt(j) - 'a']) return false;
      }
      return true;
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
