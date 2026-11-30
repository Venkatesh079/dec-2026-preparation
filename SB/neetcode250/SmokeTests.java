import java.util.*;

/** Representative executable checks; no external testing dependencies. */
public class SmokeTests {
  static int checks;

  static void eq(Object expected, Object actual) {
    checks++;
    if (!Objects.deepEquals(expected, actual))
      throw new AssertionError(
          "Check " + checks + ": expected " + show(expected) + ", got " + show(actual));
  }

  static String show(Object x) {
    return Arrays.deepToString(new Object[] {x});
  }

  public static void main(String[] args) {
    eq(new int[] {1, 2, 1, 2}, new P001().getConcatenation(new int[] {1, 2}));
    eq(true, new P002().containsDuplicate(new int[] {3, 1, 3}));
    eq(false, new P003().isAnagram("ab", "aa"));
    eq(new int[] {0, 1}, new P004().twoSum(new int[] {2, 7, 11}, 9));
    eq("fl", new P005().longestCommonPrefix(new String[] {"flower", "flow", "flight"}));
    eq(2, new P007().removeElement(new int[] {3, 2, 3, 4}, 3));
    eq(2, new P008().majorityElement(new int[] {2, 1, 2}));
    P009.MyHashSet set = new P009().new MyHashSet();
    set.add(7);
    eq(true, set.contains(7));
    set.remove(7);
    eq(false, set.contains(7));
    P010.MyHashMap map = new P010().new MyHashMap();
    map.put(2, 0);
    eq(0, map.get(2));
    map.remove(2);
    eq(-1, map.get(2));
    eq(new int[] {1, 2, 3}, new P011().sortArray(new int[] {3, 1, 2}));
    int[] colors = {2, 0, 1};
    new P012().sortColors(colors);
    eq(new int[] {0, 1, 2}, colors);
    P014 codec = new P014();
    List<String> strings = List.of("a#", "", "bc", "😀");
    eq(strings, codec.decode(codec.encode(strings)));
    P015.NumMatrix matrix = new P015().new NumMatrix(new int[][] {{1, 2}, {3, 4}});
    eq(7, matrix.sumRegion(1, 0, 1, 1));
    eq(new int[] {24, 12, 8, 6}, new P016().productExceptSelf(new int[] {1, 2, 3, 4}));
    eq(new int[] {0, 0, 0}, new P016().productExceptSelf(new int[] {0, 2, 0}));
    eq(4, new P018().longestConsecutive(new int[] {100, 4, 200, 1, 3, 2}));
    eq(1, new P018().longestConsecutive(new int[] {Integer.MAX_VALUE, Integer.MIN_VALUE}));
    eq(List.of(1), new P020().majorityElement(new int[] {1, 2, 1, 2, 1, 3}));
    eq(2, new P021().subarraySum(new int[] {1, 1, 1}, 2));
    eq(3, new P021().subarraySum(new int[] {1, -1, 0}, 0));
    eq(2, new P022().firstMissingPositive(new int[] {3, 4, -1, 1}));
    eq(true, new P025().validPalindrome("abca"));
    eq(false, new P025().validPalindrome("abc"));
    eq(3, new P028().removeDuplicates(new int[] {1, 1, 2, 2, 3}));
    eq(2, new P030().threeSum(new int[] {-1, 0, 1, 2, -1, -4}).size());
    eq(List.of(List.of(2, 2, 2, 2)), new P031().fourSum(new int[] {2, 2, 2, 2, 2}, 8));
    eq(
        List.of(),
        new P031()
            .fourSum(
                new int[] {1_000_000_000, 1_000_000_000, 1_000_000_000, 1_000_000_000},
                -294_967_296));
    int[] rotated = {1, 2, 3, 4, 5};
    new P032().rotate(rotated, 2);
    eq(new int[] {4, 5, 1, 2, 3}, rotated);
    eq(49, new P033().maxArea(new int[] {1, 8, 6, 2, 5, 4, 8, 3, 7}));
    eq(3, new P034().numRescueBoats(new int[] {1, 2, 2, 3}, 3));
    eq(6, new P035().trap(new int[] {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}));
    eq(2, new P038().lengthOfLongestSubstring("abba"));
    eq(4, new P039().characterReplacement("AABABBA", 1));
    eq(true, new P040().checkInclusion("ab", "eidbaooo"));
    eq(2, new P041().minSubArrayLen(7, new int[] {2, 3, 1, 2, 4, 3}));
    eq(List.of(1, 2, 3, 4), new P042().findClosestElements(new int[] {1, 2, 3, 4, 5}, 4, 3));
    eq("BANC", new P043().minWindow("ADOBECODEBANC", "ABC"));
    eq(new int[] {3, 3, 5}, new P044().maxSlidingWindow(new int[] {1, 3, -1, -3, 5}, 3));
    eq(30, new P045().calPoints(new String[] {"5", "2", "C", "D", "+"}));
    eq(false, new P046().isValid("([)]"));
    eq(9, new P050().evalRPN(new String[] {"2", "1", "+", "3", "*"}));
    eq(new int[] {5, 10}, new P051().asteroidCollision(new int[] {5, 10, -5}));
    eq(new int[0], new P051().asteroidCollision(new int[] {8, -8}));
    eq(new int[] {1, 1, 0, 0}, new P052().dailyTemperatures(new int[] {73, 74, 75, 71}));
    eq(2, new P054().carFleet(12, new int[] {10, 8, 0}, new int[] {2, 4, 1}));
    eq("/a/c", new P055().simplifyPath("/a/./b/../c//"));
    eq("abbbabbb", new P056().decodeString("2[a3[b]]"));
    P057.FreqStack freq = new P057().new FreqStack();
    for (int x : new int[] {5, 7, 5, 7, 4, 5}) freq.push(x);
    eq(5, freq.pop());
    eq(7, freq.pop());
    eq(10, new P058().largestRectangleArea(new int[] {2, 1, 5, 6, 2, 3}));
    eq(3, new P058().largestRectangleArea(new int[] {2, 1, 2}));
    eq(2, new P059().search(new int[] {1, 3, 5, 7}, 5));
    eq(2, new P060().searchInsert(new int[] {1, 3, 5}, 4));
    P061 guess = new P061();
    guess.hiddenNumber = 6;
    eq(6, guess.guessNumber(10));
    eq(46340, new P062().mySqrt(Integer.MAX_VALUE));
    eq(true, new P063().searchMatrix(new int[][] {{1, 3}, {5, 7}}, 5));
    eq(4, new P064().minEatingSpeed(new int[] {3, 6, 7, 11}, 8));
    eq(6, new P065().shipWithinDays(new int[] {1, 2, 3, 4, 5}, 3));
    eq(1, new P066().findMin(new int[] {4, 5, 1, 2, 3}));
    eq(4, new P067().search(new int[] {4, 5, 6, 7, 0, 1, 2}, 0));
    eq(true, new P068().search(new int[] {1, 0, 1, 1, 1}, 0));
    eq(18, new P070().splitArray(new int[] {7, 2, 5, 10, 8}, 2));
    eq(2.0, new P071().findMedianSortedArrays(new int[] {1, 3}, new int[] {2}));
    eq(
        2147483647.0,
        new P071()
            .findMedianSortedArrays(new int[] {Integer.MAX_VALUE}, new int[] {Integer.MAX_VALUE}));
    P072.MountainArray mountain =
        new P072.MountainArray() {
          int[] a = {1, 3, 5, 4, 2};

          public int get(int i) {
            return a[i];
          }

          public int length() {
            return a.length;
          }
        };
    eq(1, new P072().findInMountainArray(3, mountain));
    eq(2, new P080().findDuplicate(new int[] {1, 3, 4, 2, 2}));
    P083.LRUCache lru = new P083().new LRUCache(2);
    lru.put(1, 1);
    lru.put(2, 2);
    eq(1, lru.get(1));
    lru.put(3, 3);
    eq(-1, lru.get(2));
    P084.LFUCache lfu = new P084().new LFUCache(2);
    lfu.put(1, 1);
    lfu.put(2, 2);
    eq(1, lfu.get(1));
    lfu.put(3, 3);
    eq(-1, lfu.get(2));
    eq(3, lfu.get(3));
    lfu.put(4, 4);
    eq(-1, lfu.get(1));
    P108.TreeNode tree = new P108.TreeNode(-10);
    tree.left = new P108.TreeNode(9);
    tree.right = new P108.TreeNode(20);
    tree.right.left = new P108.TreeNode(15);
    tree.right.right = new P108.TreeNode(7);
    eq(42, new P108().maxPathSum(tree));
    P109.Codec trees = new P109().new Codec();
    P109.TreeNode root = new P109.TreeNode(1);
    root.left = new P109.TreeNode(2);
    eq("1,2,#,#,#,", trees.serialize(trees.deserialize(trees.serialize(root))));
    eq(1, new P111().lastStoneWeight(new int[] {2, 7, 4, 1, 8, 1}));
    eq(5, new P113().findKthLargest(new int[] {3, 2, 1, 5, 6, 4}, 2));
    eq(8, new P114().leastInterval("AAABBB".toCharArray(), 2));
    eq(new int[] {0, 2, 3, 1}, new P116().getOrder(new int[][] {{1, 2}, {2, 4}, {3, 2}, {4, 1}}));
    eq("aba", new P117().reorganizeString("aab"));
    eq("", new P117().reorganizeString("aaab"));
    eq(true, new P119().carPooling(new int[][] {{2, 1, 5}, {3, 5, 7}}, 3));
    P120.MedianFinder med = new P120().new MedianFinder();
    med.addNum(1);
    med.addNum(2);
    eq(1.5, med.findMedian());
    med.addNum(3);
    eq(2.0, med.findMedian());
    eq(4, new P121().findMaximizedCapital(2, 0, new int[] {1, 2, 3}, new int[] {0, 1, 1}));
    eq(6, new P122().subsetXORSum(new int[] {1, 3}));
    eq(4, new P123().subsets(new int[] {1, 2}).size());
    eq(2, new P124().combinationSum(new int[] {2, 3, 6, 7}, 7).size());
    eq(2, new P125().combinationSum2(new int[] {1, 1, 2}, 2).size());
    eq(3, new P126().combine(3, 2).size());
    eq(2, new P127().permute(new int[] {1, 2}).size());
    eq(6, new P128().subsetsWithDup(new int[] {1, 2, 2}).size());
    eq(3, new P129().permuteUnique(new int[] {1, 1, 2}).size());
    eq(List.of("(())", "()()"), new P130().generateParenthesis(2));
    char[][] board = {{'A', 'B'}, {'C', 'D'}};
    eq(true, new P131().exist(board, "ABD"));
    eq('A', board[0][0]);
    eq(2, new P132().partition("aab").size());
    eq(9, new P133().letterCombinations("23").size());
    eq(true, new P134().makesquare(new int[] {1, 1, 2, 2, 2}));
    eq(true, new P135().canPartitionKSubsets(new int[] {4, 3, 2, 3, 5, 2, 1}, 4));
    eq(2, new P136().solveNQueens(4).size());
    eq(2, new P137().totalNQueens(4));
    eq(2, new P138().wordBreak("catsanddog", List.of("cat", "cats", "and", "sand", "dog")).size());
    eq(1, new P141().minExtraChar("leetscode", new String[] {"leet", "code"}));
    eq(
        3,
        new P142()
            .findWords(new char[][] {{'a', 'b'}, {'c', 'd'}}, new String[] {"ab", "abd", "ac"})
            .size());
    eq(6, new P143().islandPerimeter(new int[][] {{1, 1}}));
    eq(
        false,
        new P144().isAlienSorted(new String[] {"apple", "app"}, "abcdefghijklmnopqrstuvwxyz"));
    eq(3, new P145().findJudge(3, new int[][] {{1, 3}, {2, 3}}));
    eq(2, new P146().numIslands(new char[][] {{'1', '1', '0'}, {'0', '0', '1'}}));
    eq(3, new P147().maxAreaOfIsland(new int[][] {{1, 1, 0}, {0, 1, 0}, {0, 0, 1}}));
    eq(2, new P150().orangesRotting(new int[][] {{2, 1, 1}}));
    eq(1, new P153().openLock(new String[0], "0001"));
    eq(false, new P154().canFinish(2, new int[][] {{0, 1}, {1, 0}}));
    eq(true, new P156().validTree(3, new int[][] {{0, 1}, {1, 2}}));
    eq(
        List.of(true, false),
        new P157()
            .checkIfPrerequisite(3, new int[][] {{0, 1}, {1, 2}}, new int[][] {{0, 2}, {2, 0}}));
    eq(2, new P158().countComponents(5, new int[][] {{0, 1}, {1, 2}, {3, 4}}));
    eq(new int[] {2, 3}, new P159().findRedundantConnection(new int[][] {{1, 2}, {1, 3}, {2, 3}}));
    eq(List.of(1, 2), new P162().findMinHeightTrees(4, new int[][] {{0, 1}, {1, 2}, {2, 3}}));
    eq(5, new P163().ladderLength("hit", "cog", List.of("hot", "dot", "dog", "lot", "log", "cog")));
    eq(2, new P164().minimumEffortPath(new int[][] {{1, 2}, {3, 4}}));
    eq(3, new P165().networkDelayTime(new int[][] {{1, 2, 1}, {2, 3, 2}}, 3, 1));
    eq(
        List.of("JFK", "NRT", "JFK", "KUL"),
        new P166()
            .findItinerary(
                List.of(List.of("JFK", "KUL"), List.of("JFK", "NRT"), List.of("NRT", "JFK"))));
    eq(5, new P167().minCostConnectPoints(new int[][] {{0, 0}, {2, 0}, {2, 3}}));
    eq(3, new P168().swimInWater(new int[][] {{0, 2}, {1, 3}}));
    eq("wertf", new P169().alienOrder(new String[] {"wrt", "wrf", "er", "ett", "rftt"}));
    eq(
        500,
        new P170()
            .findCheapestPrice(3, new int[][] {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 0));
    eq(
        200,
        new P170()
            .findCheapestPrice(3, new int[][] {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 1));
    eq(
        List.of(List.of(), List.of(0, 1, 2)),
        new P171()
            .findCriticalAndPseudoCriticalEdges(3, new int[][] {{0, 1, 1}, {1, 2, 1}, {0, 2, 1}}));
    eq(true, new P173().canTraverseAllPairs(new int[] {2, 3, 6}));
    eq(false, new P173().canTraverseAllPairs(new int[] {1, 2}));
    eq(5, new P174().climbStairs(4));
    eq(15, new P175().minCostClimbingStairs(new int[] {10, 15, 20}));
    eq(4, new P176().tribonacci(4));
    eq(12, new P177().rob(new int[] {2, 7, 9, 3, 1}));
    eq(3, new P178().rob(new int[] {2, 3, 2}));
    eq("bb", new P179().longestPalindrome("cbbd"));
    eq(6, new P180().countSubstrings("aaa"));
    eq(3, new P181().numDecodings("226"));
    eq(0, new P181().numDecodings("06"));
    eq(2, new P182().coinChange(new int[] {1, 3, 4}, 6));
    eq(6, new P183().maxProduct(new int[] {2, 3, -2, 4}));
    eq(true, new P184().wordBreak("leetcode", List.of("leet", "code")));
    eq(3, new P185().lengthOfLIS(new int[] {10, 9, 2, 5, 3, 7}));
    eq(true, new P186().canPartition(new int[] {1, 5, 11, 5}));
    eq(3, new P187().combinationSum4(new int[] {1, 2}, 3));
    eq(3, new P188().numSquares(12));
    eq(4, new P189().integerBreak(4));
    eq("Bob", new P190().stoneGameIII(new int[] {1, 2, 3, 7}));
    eq(3, new P191().uniquePaths(2, 3));
    eq(1, new P192().uniquePathsWithObstacles(new int[][] {{0, 0}, {1, 0}}));
    eq(4, new P193().minPathSum(new int[][] {{1, 3}, {2, 1}}));
    eq(3, new P194().longestCommonSubsequence("abcde", "ace"));
    eq(1, new P195().lastStoneWeightII(new int[] {2, 7, 4, 1, 8, 1}));
    eq(3, new P196().maxProfit(new int[] {1, 2, 3, 0, 2}));
    eq(4, new P197().change(5, new int[] {1, 2, 5}));
    eq(5, new P198().findTargetSumWays(new int[] {1, 1, 1, 1, 1}, 3));
    eq(4, new P198().findTargetSumWays(new int[] {0, 0, 1}, 1));
    eq(true, new P199().isInterleave("ab", "cd", "acbd"));
    eq(true, new P200().stoneGame(new int[] {5, 3, 4, 5}));
    eq(10, new P201().stoneGameII(new int[] {2, 7, 9, 4, 4}));
    eq(4, new P202().longestIncreasingPath(new int[][] {{1, 2}, {4, 3}}));
    eq(3, new P203().numDistinct("rabbbit", "rabbit"));
    eq(3, new P204().minDistance("horse", "ros"));
    eq(167, new P205().maxCoins(new int[] {3, 1, 5, 8}));
    eq(true, new P206().isMatch("aab", "c*a*b"));
    eq(false, new P206().isMatch("mississippi", "mis*is*p*."));
    eq(true, new P207().lemonadeChange(new int[] {5, 5, 5, 10, 20}));
    eq(6, new P208().maxSubArray(new int[] {-2, 1, -3, 4, -1, 2, 1}));
    eq(10, new P209().maxSubarraySumCircular(new int[] {5, -3, 5}));
    eq(-2, new P209().maxSubarraySumCircular(new int[] {-3, -2, -5}));
    eq(5, new P210().maxTurbulenceSize(new int[] {9, 4, 2, 10, 7, 8}));
    eq(true, new P211().canJump(new int[] {2, 3, 1, 1, 4}));
    eq(2, new P212().jump(new int[] {2, 3, 1, 1, 4}));
    eq(true, new P213().canReach("011010", 2, 3));
    eq(3, new P214().canCompleteCircuit(new int[] {1, 2, 3, 4, 5}, new int[] {3, 4, 5, 1, 2}));
    eq(true, new P215().isNStraightHand(new int[] {1, 2, 3, 6, 2, 3, 4, 7, 8}, 3));
    eq("Dire", new P216().predictPartyVictory("RDD"));
    eq(true, new P217().mergeTriplets(new int[][] {{2, 3, 4}, {1, 7, 5}}, new int[] {2, 7, 5}));
    eq(List.of(3, 1), new P218().partitionLabels("abac"));
    eq(true, new P219().checkValidString("(*)"));
    eq(5, new P220().candy(new int[] {1, 0, 2}));
    eq(
        new int[][] {{1, 5}, {6, 9}},
        new P221().insert(new int[][] {{1, 3}, {6, 9}}, new int[] {2, 5}));
    eq(new int[][] {{1, 6}, {8, 10}}, new P222().merge(new int[][] {{1, 3}, {2, 6}, {8, 10}}));
    eq(1, new P223().eraseOverlapIntervals(new int[][] {{1, 2}, {2, 3}, {1, 3}}));
    eq(true, new P224().canAttendMeetings(new int[][] {{0, 10}, {10, 20}}));
    eq(2, new P225().minMeetingRooms(new int[][] {{0, 30}, {5, 10}, {15, 20}}));
    eq(0, new P226().mostBooked(2, new int[][] {{0, 10}, {1, 5}, {2, 7}, {3, 4}}));
    eq(new int[] {2, 4}, new P227().minInterval(new int[][] {{1, 4}, {2, 3}}, new int[] {2, 4}));
    eq("AB", new P228().convertToTitle(28));
    eq("ABC", new P229().gcdOfStrings("ABCABC", "ABC"));
    eq(
        new int[][] {{1, 4}, {2, 5}, {3, 6}},
        new P231().transpose(new int[][] {{1, 2, 3}, {4, 5, 6}}));
    int[][] image = {{1, 2}, {3, 4}};
    new P232().rotate(image);
    eq(new int[][] {{3, 1}, {4, 2}}, image);
    eq(List.of(1, 2, 3, 6, 5, 4), new P233().spiralOrder(new int[][] {{1, 2, 3}, {4, 5, 6}}));
    int[][] zero = {{1, 0}, {3, 4}};
    new P234().setZeroes(zero);
    eq(new int[][] {{0, 0}, {3, 0}}, zero);
    eq(true, new P235().isHappy(19));
    eq(false, new P235().isHappy(2));
    eq(new int[] {1, 0, 0}, new P236().plusOne(new int[] {9, 9}));
    eq(1904, new P237().romanToInt("MCMIV"));
    eq(1024.0, new P238().myPow(2, 10));
    eq(1.0, new P238().myPow(1, Integer.MIN_VALUE));
    eq("408", new P239().multiply("12", "34"));
    eq("0", new P239().multiply("0", "123"));
    P240.DetectSquares squares = new P240().new DetectSquares();
    squares.add(new int[] {3, 10});
    squares.add(new int[] {11, 2});
    squares.add(new int[] {3, 2});
    eq(1, squares.count(new int[] {11, 10}));
    squares.add(new int[] {3, 2});
    eq(2, squares.count(new int[] {11, 10}));
    eq(4, new P241().singleNumber(new int[] {4, 1, 2, 1, 2}));
    eq(32, new P242().hammingWeight(-1));
    eq(new int[] {0, 1, 1, 2, 1, 2}, new P243().countBits(5));
    eq("1000", new P244().addBinary("101", "11"));
    eq(Integer.MIN_VALUE, new P245().reverseBits(1));
    eq(2, new P246().missingNumber(new int[] {3, 0, 1}));
    eq(8, new P247().getSum(3, 5));
    eq(-1, new P247().getSum(-3, 2));
    eq(321, new P248().reverse(123));
    eq(0, new P248().reverse(1534236469));
    eq(4, new P249().rangeBitwiseAnd(5, 7));
    eq(6L, new P250().minEnd(3, 4));
    System.out.println("Passed " + checks + " representative checks.");
  }
}
