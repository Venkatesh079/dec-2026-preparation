import java.util.*;

public class P114 {
    int leastInterval(char[] tasks, int n) {
      int[] f = new int[26];
      for (char c : tasks) f[c - 'A']++;
      int max = 0, ties = 0;
      for (int x : f) {
        if (x > max) {
          max = x;
          ties = 1;
        } else if (x == max) ties++;
      }
      return Math.max(tasks.length, (max - 1) * (n + 1) + ties);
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
