import java.util.*;

public class P140 {
    class WordDictionary {
      static class T {
        T[] next = new T[26];
        boolean end;
      }
    
      T root = new T();
    
      public void addWord(String word) {
        T p = root;
        for (char c : word.toCharArray()) {
          int i = c - 'a';
          if (p.next[i] == null) p.next[i] = new T();
          p = p.next[i];
        }
        p.end = true;
      }
    
      public boolean search(String word) {
        return match(root, word, 0);
      }
    
      boolean match(T p, String s, int i) {
        if (p == null) return false;
        if (i == s.length()) return p.end;
        char c = s.charAt(i);
        if (c != '.') return match(p.next[c - 'a'], s, i + 1);
        for (T x : p.next) if (x != null && match(x, s, i + 1)) return true;
        return false;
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
