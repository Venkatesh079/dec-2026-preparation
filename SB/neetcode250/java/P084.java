import java.util.*;

public class P084 {
    class LFUCache {
      int capacity, min;
      Map<Integer, int[]> data = new HashMap<>();
      Map<Integer, LinkedHashSet<Integer>> groups = new HashMap<>();
    
      public LFUCache(int capacity) {
        this.capacity = capacity;
      }
    
      void touch(int key) {
        int[] e = data.get(key);
        int f = e[1];
        groups.get(f).remove(key);
        if (f == min && groups.get(f).isEmpty()) min++;
        e[1]++;
        groups.computeIfAbsent(f + 1, k -> new LinkedHashSet<>()).add(key);
      }
    
      public int get(int key) {
        if (!data.containsKey(key)) return -1;
        touch(key);
        return data.get(key)[0];
      }
    
      public void put(int key, int value) {
        if (capacity == 0) return;
        if (data.containsKey(key)) {
          data.get(key)[0] = value;
          touch(key);
          return;
        }
        if (data.size() == capacity) {
          LinkedHashSet<Integer> g = groups.get(min);
          int victim = g.iterator().next();
          g.remove(victim);
          data.remove(victim);
        }
        data.put(key, new int[] {value, 1});
        groups.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
        min = 1;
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
