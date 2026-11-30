import java.util.*;

public class P160 {
    List<List<String>> accountsMerge(List<List<String>> accounts) {
      DSU d = new DSU(accounts.size());
      Map<String, Integer> owner = new HashMap<>();
      for (int i = 0; i < accounts.size(); i++)
        for (int j = 1; j < accounts.get(i).size(); j++) {
          Integer prev = owner.putIfAbsent(accounts.get(i).get(j), i);
          if (prev != null) d.union(i, prev);
        }
      Map<Integer, List<String>> groups = new HashMap<>();
      for (String email : owner.keySet())
        groups.computeIfAbsent(d.find(owner.get(email)), k -> new ArrayList<>()).add(email);
      List<List<String>> out = new ArrayList<>();
      for (int root : groups.keySet()) {
        List<String> emails = groups.get(root);
        Collections.sort(emails);
        emails.add(0, accounts.get(root).get(0));
        out.add(emails);
      }
      return out;
    }
    
    static class DSU {
      int[] p, size;
    
      DSU(int n) {
        p = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
          p[i] = i;
          size[i] = 1;
        }
      }
    
      int find(int x) {
        while (x != p[x]) {
          p[x] = p[p[x]];
          x = p[x];
        }
        return x;
      }
    
      boolean union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return false;
        if (size[a] < size[b]) {
          int t = a;
          a = b;
          b = t;
        }
        p[b] = a;
        size[a] += size[b];
        return true;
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
