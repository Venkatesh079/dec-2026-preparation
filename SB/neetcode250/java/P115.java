import java.util.*;

public class P115 {
    class Twitter {
      long clock;
      Map<Integer, List<long[]>> tweets = new HashMap<>();
      Map<Integer, Set<Integer>> follows = new HashMap<>();
    
      public void postTweet(int userId, int tweetId) {
        tweets.computeIfAbsent(userId, k -> new ArrayList<>()).add(new long[] {clock++, tweetId});
      }
    
      public List<Integer> getNewsFeed(int userId) {
        Set<Integer> users = new HashSet<>(follows.getOrDefault(userId, Collections.emptySet()));
        users.add(userId);
        PriorityQueue<long[]> q = new PriorityQueue<>((a, b) -> Long.compare(b[0], a[0]));
        for (int u : users) q.addAll(tweets.getOrDefault(u, Collections.emptyList()));
        List<Integer> out = new ArrayList<>();
        while (out.size() < 10 && !q.isEmpty()) out.add((int) q.remove()[1]);
        return out;
      }
    
      public void follow(int followerId, int followeeId) {
        follows.computeIfAbsent(followerId, k -> new HashSet<>()).add(followeeId);
      }
    
      public void unfollow(int followerId, int followeeId) {
        Set<Integer> s = follows.get(followerId);
        if (s != null) s.remove(followeeId);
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
