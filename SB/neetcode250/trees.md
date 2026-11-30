# Trees

[Back to index](README.md)

## 087. Binary Tree Inorder Traversal

**Easy** · [Problem](https://leetcode.com/problems/binary-tree-inorder-traversal/) · [Compilable Java](java/P087.java)

**Approach and explanation.** Depth-first traversal visits the node between its left and right subtrees.

```java
List<Integer> inorderTraversal(TreeNode root) {
  List<Integer> out = new ArrayList<>();
  walk(root, out);
  return out;
}

void walk(TreeNode n, List<Integer> out) {
  if (n == null) return;
  walk(n.left, out);
  out.add(n.val);
  walk(n.right, out);
}
```

**Dry run.** Tree 2 with left1,right3 → [1,2,3].

**Time and space complexity.** O(n) time; O(h) recursion space plus O(n) output.

**Follow-up.** How would an explicit stack replace recursion?

## 088. Binary Tree Preorder Traversal

**Easy** · [Problem](https://leetcode.com/problems/binary-tree-preorder-traversal/) · [Compilable Java](java/P088.java)

**Approach and explanation.** Depth-first traversal visits the node before both subtrees.

```java
List<Integer> preorderTraversal(TreeNode root) {
  List<Integer> out = new ArrayList<>();
  walk(root, out);
  return out;
}

void walk(TreeNode n, List<Integer> out) {
  if (n == null) return;
  out.add(n.val);
  walk(n.left, out);
  walk(n.right, out);
}
```

**Dry run.** Tree 2 with left1,right3 → [2,1,3].

**Time and space complexity.** O(n) time; O(h) recursion space plus O(n) output.

**Follow-up.** How would an explicit stack replace recursion?

## 089. Binary Tree Postorder Traversal

**Easy** · [Problem](https://leetcode.com/problems/binary-tree-postorder-traversal/) · [Compilable Java](java/P089.java)

**Approach and explanation.** Depth-first traversal visits the node after both subtrees.

```java
List<Integer> postorderTraversal(TreeNode root) {
  List<Integer> out = new ArrayList<>();
  walk(root, out);
  return out;
}

void walk(TreeNode n, List<Integer> out) {
  if (n == null) return;
  walk(n.left, out);
  walk(n.right, out);
  out.add(n.val);
}
```

**Dry run.** Tree 2 with left1,right3 → [1,3,2].

**Time and space complexity.** O(n) time; O(h) recursion space plus O(n) output.

**Follow-up.** How would an explicit stack replace recursion?

## 090. Invert Binary Tree

**Easy** · [Problem](https://leetcode.com/problems/invert-binary-tree/) · [Compilable Java](java/P090.java)

**Approach and explanation.** Recursively invert each child and exchange the resulting child pointers.

```java
TreeNode invertTree(TreeNode root) {
  if (root == null) return null;
  TreeNode l = invertTree(root.left);
  root.left = invertTree(root.right);
  root.right = l;
  return root;
}
```

**Dry run.** 2(left1,right3) →2(left3,right1).

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** How would breadth-first traversal avoid deep recursion?

## 091. Maximum Depth of Binary Tree

**Easy** · [Problem](https://leetcode.com/problems/maximum-depth-of-binary-tree/) · [Compilable Java](java/P091.java)

**Approach and explanation.** The depth of a nonempty tree is one plus the larger child depth; the empty tree has depth zero.

```java
int maxDepth(TreeNode root) {
  return root == null ? 0 : 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
}
```

**Dry run.** Root with a two-node left chain and no right child →1+max(2,0)=3.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** When is BFS preferable for a very deep tree?

## 092. Diameter of Binary Tree

**Easy** · [Problem](https://leetcode.com/problems/diameter-of-binary-tree/) · [Compilable Java](java/P092.java)

**Approach and explanation.** Return subtree heights while recording leftHeight+rightHeight at each node. That sum counts edges on the longest path through the node.

```java
int diameterOfBinaryTree(TreeNode root) {
  int[] best = {0};
  height(root, best);
  return best[0];
}

int height(TreeNode n, int[] best) {
  if (n == null) return 0;
  int l = height(n.left, best), r = height(n.right, best);
  best[0] = Math.max(best[0], l + r);
  return 1 + Math.max(l, r);
}
```

**Dry run.** Root with left height2,right height1 → candidate diameter3 edges.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** Why need the longest path not pass through the root?

## 093. Balanced Binary Tree

**Easy** · [Problem](https://leetcode.com/problems/balanced-binary-tree/) · [Compilable Java](java/P093.java)

**Approach and explanation.** Return height for balanced subtrees and −1 for an unbalanced subtree, propagating failure immediately.

```java
boolean isBalanced(TreeNode root) {
  return height(root) >= 0;
}

int height(TreeNode n) {
  if (n == null) return 0;
  int l = height(n.left);
  if (l < 0) return -1;
  int r = height(n.right);
  return r < 0 || Math.abs(l - r) > 1 ? -1 : 1 + Math.max(l, r);
}
```

**Dry run.** A root with left height2,right height0 returns−1 because difference2 exceeds1.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** Why can recomputing heights independently become quadratic?

## 094. Same Tree

**Easy** · [Problem](https://leetcode.com/problems/same-tree/) · [Compilable Java](java/P094.java)

**Approach and explanation.** Trees match only when both roots are absent, or both values and both corresponding subtrees match.

```java
boolean isSameTree(TreeNode a, TreeNode b) {
  if (a == null || b == null) return a == b;
  return a.val == b.val && isSameTree(a.left, b.left) && isSameTree(a.right, b.right);
}
```

**Dry run.** 1(left2) vs1(right2): values match, left null/non-null mismatch → false.

**Time and space complexity.** O(min(n,m)) visited nodes time; O(min(h1,h2)) stack.

**Follow-up.** How would you compare tree shape while ignoring values?

## 095. Subtree of Another Tree

**Easy** · [Problem](https://leetcode.com/problems/subtree-of-another-tree/) · [Compilable Java](java/P095.java)

**Approach and explanation.** Try each source node as the candidate root and compare complete subtree structure and values.

```java
boolean isSubtree(TreeNode root, TreeNode sub) {
  if (sub == null) return true;
  if (root == null) return false;
  return same(root, sub) || isSubtree(root.left, sub) || isSubtree(root.right, sub);
}

boolean same(TreeNode a, TreeNode b) {
  if (a == null || b == null) return a == b;
  return a.val == b.val && same(a.left, b.left) && same(a.right, b.right);
}
```

**Dry run.** Source3(left4(left1,right2),right5), target4(left1,right2): comparison at3 fails, at4 succeeds.

**Time and space complexity.** O(nm) worst-case time; O(h1+h2) stack.

**Follow-up.** How could serialization plus linear string matching improve the bound?

## 096. Lowest Common Ancestor of a Binary Search Tree

**Medium** · [Problem](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/) · [Compilable Java](java/P096.java)

**Approach and explanation.** In a BST, descend left if both targets are smaller and right if both are larger. The first split, including equality, is their lowest common ancestor.

```java
TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
  while (root != null) {
    if (p.val < root.val && q.val < root.val) root = root.left;
    else if (p.val > root.val && q.val > root.val) root = root.right;
    else return root;
  }
  return null;
}
```

**Dry run.** Root6, targets2 and8 split immediately →6.

**Time and space complexity.** O(h) time; O(1) space.

**Follow-up.** What changes for a general binary tree?

## 097. Insert into a Binary Search Tree

**Medium** · [Problem](https://leetcode.com/problems/insert-into-a-binary-search-tree/) · [Compilable Java](java/P097.java)

**Approach and explanation.** Follow BST comparisons until the appropriate null child, then attach a new leaf. The problem guarantees a new distinct value.

```java
TreeNode insertIntoBST(TreeNode root, int val) {
  if (root == null) return new TreeNode(val);
  if (val < root.val) root.left = insertIntoBST(root.left, val);
  else root.right = insertIntoBST(root.right, val);
  return root;
}
```

**Dry run.** Insert3 into4(left2): go left then right; attach3 under2.

**Time and space complexity.** O(h) time; O(h) stack.

**Follow-up.** How do balanced trees keep h logarithmic?

## 098. Delete Node in a BST

**Medium** · [Problem](https://leetcode.com/problems/delete-node-in-a-bst/) · [Compilable Java](java/P098.java)

**Approach and explanation.** Find the key by BST order. A node with one missing child is replaced by its other child; with two children, copy its inorder successor and delete that successor.

```java
TreeNode deleteNode(TreeNode root, int key) {
  if (root == null) return null;
  if (key < root.val) root.left = deleteNode(root.left, key);
  else if (key > root.val) root.right = deleteNode(root.right, key);
  else {
    if (root.left == null) return root.right;
    if (root.right == null) return root.left;
    TreeNode s = root.right;
    while (s.left != null) s = s.left;
    root.val = s.val;
    root.right = deleteNode(root.right, s.val);
  }
  return root;
}
```

**Dry run.** Delete2 from2(left1,right3): successor3 replaces value2; remove old3 →3(left1).

**Time and space complexity.** O(h) time; O(h) stack.

**Follow-up.** Could you use the inorder predecessor instead?

## 099. Binary Tree Level Order Traversal

**Medium** · [Problem](https://leetcode.com/problems/binary-tree-level-order-traversal/) · [Compilable Java](java/P099.java)

**Approach and explanation.** BFS processes exactly the queue size present at the start of each level, isolating one output row.

```java
List<List<Integer>> levelOrder(TreeNode root) {
  List<List<Integer>> out = new ArrayList<>();
  if (root == null) return out;
  Queue<TreeNode> q = new ArrayDeque<>();
  q.add(root);
  while (!q.isEmpty()) {
    List<Integer> row = new ArrayList<>();
    for (int k = q.size(); k > 0; k--) {
      TreeNode n = q.remove();
      row.add(n.val);
      if (n.left != null) q.add(n.left);
      if (n.right != null) q.add(n.right);
    }
    out.add(row);
  }
  return out;
}
```

**Dry run.** 3(left9,right20(left15,right7)) → [3],[9,20],[15,7].

**Time and space complexity.** O(n) time; O(w) queue plus output, w maximum width.

**Follow-up.** How would zigzag order change output assembly?

## 100. Binary Tree Right Side View

**Medium** · [Problem](https://leetcode.com/problems/binary-tree-right-side-view/) · [Compilable Java](java/P100.java)

**Approach and explanation.** Visit right children before left children. The first node reached at each depth is the visible right-side node.

```java
List<Integer> rightSideView(TreeNode root) {
  List<Integer> out = new ArrayList<>();
  view(root, 0, out);
  return out;
}

void view(TreeNode n, int d, List<Integer> out) {
  if (n == null) return;
  if (d == out.size()) out.add(n.val);
  view(n.right, d + 1, out);
  view(n.left, d + 1, out);
}
```

**Dry run.** 1(left2(right5),right3) → depth0=1,depth1=3,depth2=5.

**Time and space complexity.** O(n) time; O(h) stack plus output.

**Follow-up.** How would left-side view alter the traversal?

## 101. Construct Quad Tree

**Medium** · [Problem](https://leetcode.com/problems/construct-quad-tree/) · [Compilable Java](java/P101.java)

**Approach and explanation.** For each square, test uniformity. A uniform square becomes a leaf; otherwise split it into four equal quadrants. Uses the supplied quad-tree Node constructor.

```java
Node construct(int[][] grid) {
  return quad(grid, 0, 0, grid.length);
}

Node quad(int[][] a, int r, int c, int size) {
  boolean same = true;
  for (int i = r; i < r + size; i++)
    for (int j = c; j < c + size; j++) if (a[i][j] != a[r][c]) same = false;
  if (same) return new Node(a[r][c] == 1, true);
  int h = size / 2;
  return new Node(
      false,
      false,
      quad(a, r, c, h),
      quad(a, r, c + h, h),
      quad(a, r + h, c, h),
      quad(a, r + h, c + h, h));
}
```

**Dry run.** [[1,1],[0,0]] is mixed → internal root with leaves true,true,false,false.

**Time and space complexity.** O(n² log n) time from repeated scans; O(log n) stack plus O(n²) output.

**Follow-up.** How can a 2D prefix sum reduce uniformity tests to constant time?

## 102. Count Good Nodes In Binary Tree

**Medium** · [Problem](https://leetcode.com/problems/count-good-nodes-in-binary-tree/) · [Compilable Java](java/P102.java)

**Approach and explanation.** Carry the largest value on the root-to-parent path. A node is good when its value is at least that maximum.

```java
int goodNodes(TreeNode root) {
  return count(root, Integer.MIN_VALUE);
}

int count(TreeNode n, int max) {
  if (n == null) return 0;
  return (n.val >= max ? 1 : 0)
      + count(n.left, Math.max(max, n.val))
      + count(n.right, Math.max(max, n.val));
}
```

**Dry run.** 3(left1(left3),right4): root3 good,1 bad, descendant3 good,4 good →3.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** Why must the maximum be path-specific rather than global?

## 103. Validate Binary Search Tree

**Medium** · [Problem](https://leetcode.com/problems/validate-binary-search-tree/) · [Compilable Java](java/P103.java)

**Approach and explanation.** Carry strict lower and upper bounds inherited from all ancestors. A local parent comparison alone cannot enforce the full BST rule.

```java
boolean isValidBST(TreeNode root) {
  return valid(root, Long.MIN_VALUE, Long.MAX_VALUE);
}

boolean valid(TreeNode n, long low, long high) {
  return n == null
      || (low < n.val
          && n.val < high
          && valid(n.left, low, n.val)
          && valid(n.right, n.val, high));
}
```

**Dry run.** 5(right4(left3,right6)) fails immediately because4 must exceed5.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** How would allowing equal values on one side change the bounds?

## 104. Kth Smallest Element In a Bst

**Medium** · [Problem](https://leetcode.com/problems/kth-smallest-element-in-a-bst/) · [Compilable Java](java/P104.java)

**Approach and explanation.** Inorder visits BST values in ascending order. Use an explicit stack and stop at the kth visited node.

```java
int kthSmallest(TreeNode root, int k) {
  Deque<TreeNode> s = new ArrayDeque<>();
  while (root != null || !s.isEmpty()) {
    while (root != null) {
      s.push(root);
      root = root.left;
    }
    root = s.pop();
    if (--k == 0) return root.val;
    root = root.right;
  }
  throw new IllegalArgumentException();
}
```

**Dry run.** 3(left1(right2),right4),k2: visit1 then2 →2.

**Time and space complexity.** O(h+k) time; O(h) space.

**Follow-up.** How would subtree sizes support repeated kth queries?

## 105. Construct Binary Tree From Preorder And Inorder Traversal

**Medium** · [Problem](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/) · [Compilable Java](java/P105.java)

**Approach and explanation.** The next preorder value is the subtree root. Its inorder index separates left and right subtrees; construct left first to consume preorder correctly. Assumes unique values.

```java
TreeNode buildTree(int[] preorder, int[] inorder) {
  Map<Integer, Integer> pos = new HashMap<>();
  for (int i = 0; i < inorder.length; i++) pos.put(inorder[i], i);
  return build(preorder, new int[] {0}, pos, 0, inorder.length);
}

TreeNode build(int[] pre, int[] index, Map<Integer, Integer> pos, int l, int r) {
  if (l >= r) return null;
  TreeNode n = new TreeNode(pre[index[0]++]);
  int m = pos.get(n.val);
  n.left = build(pre, index, pos, l, m);
  n.right = build(pre, index, pos, m + 1, r);
  return n;
}
```

**Dry run.** pre[3,9,20],in[9,3,20]: root3 splits left9 and right20.

**Time and space complexity.** Expected O(n) time; O(n) map and recursion space.

**Follow-up.** Why do duplicates make reconstruction ambiguous?

## 106. House Robber III

**Medium** · [Problem](https://leetcode.com/problems/house-robber-iii/) · [Compilable Java](java/P106.java)

**Approach and explanation.** Return two states: best when skipping this node, and best when taking it. Taking forbids taking either child; skipping allows each child’s best state.

```java
int rob(TreeNode root) {
  int[] x = states(root);
  return Math.max(x[0], x[1]);
}

int[] states(TreeNode n) {
  if (n == null) return new int[2];
  int[] l = states(n.left), r = states(n.right);
  return new int[] {Math.max(l[0], l[1]) + Math.max(r[0], r[1]), n.val + l[0] + r[0]};
}
```

**Dry run.** 3 with children2 and3: take root=3; skip root=2+3=5 →5.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** How would you reconstruct which houses are robbed?

## 107. Delete Leaves With a Given Value

**Medium** · [Problem](https://leetcode.com/problems/delete-leaves-with-a-given-value/) · [Compilable Java](java/P107.java)

**Approach and explanation.** Delete matching leaves after processing both children. Postorder handles newly exposed matching leaves during the same traversal.

```java
TreeNode removeLeafNodes(TreeNode root, int target) {
  if (root == null) return null;
  root.left = removeLeafNodes(root.left, target);
  root.right = removeLeafNodes(root.right, target);
  return root.left == null && root.right == null && root.val == target ? null : root;
}
```

**Dry run.** 1(left2(left2)): inner2 disappears, then outer2 becomes a matching leaf and disappears →1.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** Why would preorder need repeated passes?

## 108. Binary Tree Maximum Path Sum

**Hard** · [Problem](https://leetcode.com/problems/binary-tree-maximum-path-sum/) · [Compilable Java](java/P108.java)

**Approach and explanation.** Return the best downward path to the parent, discarding negative gains. Update the global answer with both child gains joined through the current node.

```java
int maxPathSum(TreeNode root) {
  int[] best = {Integer.MIN_VALUE};
  gain(root, best);
  return best[0];
}

int gain(TreeNode n, int[] best) {
  if (n == null) return 0;
  int l = Math.max(0, gain(n.left, best)), r = Math.max(0, gain(n.right, best));
  best[0] = Math.max(best[0], n.val + l + r);
  return n.val + Math.max(l, r);
}
```

**Dry run.** -10(left9,right20(left15,right7)): at20 candidate15+20+7=42; root cannot improve it.

**Time and space complexity.** O(n) time; O(h) stack.

**Follow-up.** Why can the returned path use at most one child?

## 109. Serialize And Deserialize Binary Tree

**Hard** · [Problem](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/) · [Compilable Java](java/P109.java)

**Approach and explanation.** Preorder with explicit null markers preserves both values and shape. Deserialize by consuming one token per recursive node or null.

```java
class Codec {
  public String serialize(TreeNode root) {
    StringBuilder b = new StringBuilder();
    write(root, b);
    return b.toString();
  }

  void write(TreeNode n, StringBuilder b) {
    if (n == null) {
      b.append("#,");
      return;
    }
    b.append(n.val).append(',');
    write(n.left, b);
    write(n.right, b);
  }

  public TreeNode deserialize(String data) {
    return read(data.split(","), new int[] {0});
  }

  TreeNode read(String[] a, int[] i) {
    String s = a[i[0]++];
    if (s.equals("#")) return null;
    TreeNode n = new TreeNode(Integer.parseInt(s));
    n.left = read(a, i);
    n.right = read(a, i);
    return n;
  }
}
```

**Dry run.** 1(left2) → 1,2,#,#,#, → consume root1, left2 with null children, right null.

**Time and space complexity.** O(n) time and serialized space; O(h) stack plus O(n) token storage.

**Follow-up.** Why is preorder without null markers insufficient for a general binary tree?
