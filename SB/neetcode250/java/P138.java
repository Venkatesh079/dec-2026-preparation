import java.util.*;

public class P138 {
    List<String> wordBreak(String s, List<String> wordDict) {
      return sentences(s, 0, new HashSet<>(wordDict), new HashMap<>());
    }
    
    List<String> sentences(String s, int i, Set<String> dict, Map<Integer, List<String>> memo) {
      if (memo.containsKey(i)) return memo.get(i);
      List<String> out = new ArrayList<>();
      if (i == s.length()) out.add("");
      for (int j = i + 1; j <= s.length(); j++) {
        String word = s.substring(i, j);
        if (dict.contains(word))
          for (String tail : sentences(s, j, dict, memo))
            out.add(word + (tail.isEmpty() ? "" : " " + tail));
      }
      memo.put(i, out);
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
