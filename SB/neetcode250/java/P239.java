import java.util.*;

public class P239 {
    String multiply(String a, String b) {
      int[] out = new int[a.length() + b.length()];
      for (int i = a.length() - 1; i >= 0; i--)
        for (int j = b.length() - 1; j >= 0; j--) {
          int p = i + j + 1, sum = out[p] + (a.charAt(i) - '0') * (b.charAt(j) - '0');
          out[p] = sum % 10;
          out[p - 1] += sum / 10;
        }
      StringBuilder s = new StringBuilder();
      for (int x : out) if (x != 0 || s.length() > 0) s.append(x);
      return s.length() == 0 ? "0" : s.toString();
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
