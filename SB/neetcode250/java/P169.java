import java.util.*;

public class P169 {
    String alienOrder(String[] words) {
      Map<Character, Set<Character>> g = new HashMap<>();
      Map<Character, Integer> in = new HashMap<>();
      for (String w : words)
        for (char c : w.toCharArray()) {
          g.computeIfAbsent(c, k -> new HashSet<>());
          in.putIfAbsent(c, 0);
        }
      for (int i = 1; i < words.length; i++) {
        String a = words[i - 1], b = words[i];
        int j = 0;
        while (j < Math.min(a.length(), b.length()) && a.charAt(j) == b.charAt(j)) j++;
        if (j == Math.min(a.length(), b.length())) {
          if (a.length() > b.length()) return "";
        } else if (g.get(a.charAt(j)).add(b.charAt(j))) in.merge(b.charAt(j), 1, Integer::sum);
      }
      Queue<Character> q = new ArrayDeque<>();
      for (char c : in.keySet()) if (in.get(c) == 0) q.add(c);
      StringBuilder out = new StringBuilder();
      while (!q.isEmpty()) {
        char c = q.remove();
        out.append(c);
        for (char x : g.get(c)) if (in.merge(x, -1, Integer::sum) == 0) q.add(x);
      }
      return out.length() == in.size() ? out.toString() : "";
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
