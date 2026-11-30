import java.util.*;

public class P133 {
    List<String> letterCombinations(String digits) {
      List<String> out = new ArrayList<>();
      if (digits.isEmpty()) return out;
      out.add("");
      String[] map = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};
      for (char d : digits.toCharArray()) {
        List<String> next = new ArrayList<>();
        for (String p : out) for (char c : map[d - '0'].toCharArray()) next.add(p + c);
        out = next;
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
