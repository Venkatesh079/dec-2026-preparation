import java.util.*;

public class P139 {
    class Trie {
      Trie[] children = new Trie[26];
      boolean terminal;
    
      public void insert(String word) {
        Trie p = this;
        for (char c : word.toCharArray()) {
          int i = c - 'a';
          if (p.children[i] == null) p.children[i] = new Trie();
          p = p.children[i];
        }
        p.terminal = true;
      }
    
      Trie node(String s) {
        Trie p = this;
        for (char c : s.toCharArray()) {
          p = p.children[c - 'a'];
          if (p == null) return null;
        }
        return p;
      }
    
      public boolean search(String word) {
        Trie p = node(word);
        return p != null && p.terminal;
      }
    
      public boolean startsWith(String prefix) {
        return node(prefix) != null;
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
