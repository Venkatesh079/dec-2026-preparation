import java.util.*;

public class P163 {
    int ladderLength(String beginWord, String endWord, List<String> wordList) {
      Set<String> remaining = new HashSet<>(wordList);
      if (!remaining.contains(endWord)) return 0;
      Queue<String> q = new ArrayDeque<>();
      q.add(beginWord);
      remaining.remove(beginWord);
      int length = 1;
      while (!q.isEmpty()) {
        for (int k = q.size(); k > 0; k--) {
          String s = q.remove();
          if (s.equals(endWord)) return length;
          char[] a = s.toCharArray();
          for (int i = 0; i < a.length; i++) {
            char old = a[i];
            for (char c = 'a'; c <= 'z'; c++) {
              a[i] = c;
              String next = new String(a);
              if (remaining.remove(next)) q.add(next);
            }
            a[i] = old;
          }
        }
        length++;
      }
      return 0;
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
