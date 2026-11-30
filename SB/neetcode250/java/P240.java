import java.util.*;

public class P240 {
    class DetectSquares {
      Map<Integer, Map<Integer, Integer>> points = new HashMap<>();
    
      public void add(int[] point) {
        points.computeIfAbsent(point[0], k -> new HashMap<>()).merge(point[1], 1, Integer::sum);
      }
    
      int at(int x, int y) {
        return points.getOrDefault(x, Collections.emptyMap()).getOrDefault(y, 0);
      }
    
      public int count(int[] point) {
        int x = point[0], y = point[1], ans = 0;
        for (Map.Entry<Integer, Integer> e :
            points.getOrDefault(x, Collections.emptyMap()).entrySet()) {
          int yy = e.getKey(), d = yy - y;
          if (d == 0) continue;
          ans += e.getValue() * (at(x + d, y) * at(x + d, yy) + at(x - d, y) * at(x - d, yy));
        }
        return ans;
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
