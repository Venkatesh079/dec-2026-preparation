import java.util.*;

public class P153 {
    int openLock(String[] deadends, String target) {
      Set<String> seen = new HashSet<>(Arrays.asList(deadends));
      if (!seen.add("0000")) return -1;
      Queue<String> q = new ArrayDeque<>();
      q.add("0000");
      int steps = 0;
      while (!q.isEmpty()) {
        for (int k = q.size(); k > 0; k--) {
          String s = q.remove();
          if (s.equals(target)) return steps;
          for (int i = 0; i < 4; i++)
            for (int d : new int[] {-1, 1}) {
              char[] a = s.toCharArray();
              a[i] = (char) ('0' + (a[i] - '0' + d + 10) % 10);
              String next = new String(a);
              if (seen.add(next)) q.add(next);
            }
        }
        steps++;
      }
      return -1;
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
