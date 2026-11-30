# Linked List

[Back to index](README.md)

## 073. Reverse Linked List

**Easy** · [Problem](https://leetcode.com/problems/reverse-linked-list/) · [Compilable Java](java/P073.java)

**Approach and explanation.** Redirect each next pointer toward the already reversed prefix; save the next node before overwriting it.

```java
ListNode reverseList(ListNode head) {
  ListNode prev = null;
  while (head != null) {
    ListNode next = head.next;
    head.next = prev;
    prev = head;
    head = next;
  }
  return prev;
}
```

**Dry run.** 1→2→3: reverse1→null, then2→1, then3→2→1.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would recursion change stack usage?

## 074. Merge Two Sorted Lists

**Easy** · [Problem](https://leetcode.com/problems/merge-two-sorted-lists/) · [Compilable Java](java/P074.java)

**Approach and explanation.** Repeatedly attach the smaller current node to a dummy-headed output chain. Append the remaining suffix when either input ends.

```java
ListNode mergeTwoLists(ListNode a, ListNode b) {
  ListNode d = new ListNode(0), t = d;
  while (a != null && b != null) {
    if (a.val <= b.val) {
      t.next = a;
      a = a.next;
    } else {
      t.next = b;
      b = b.next;
    }
    t = t.next;
  }
  t.next = a != null ? a : b;
  return d.next;
}
```

**Dry run.** 1→3 and2→4: take1,2,3; append4.

**Time and space complexity.** O(n+m) time; O(1) space; relinks input nodes.

**Follow-up.** How would you preserve both input lists?

## 075. Linked List Cycle

**Easy** · [Problem](https://leetcode.com/problems/linked-list-cycle/) · [Compilable Java](java/P075.java)

**Approach and explanation.** A slow pointer moves one step and a fast pointer two. Inside a cycle their relative position advances by one and must eventually coincide.

```java
boolean hasCycle(ListNode head) {
  ListNode slow = head, fast = head;
  while (fast != null && fast.next != null) {
    slow = slow.next;
    fast = fast.next.next;
    if (slow == fast) return true;
  }
  return false;
}
```

**Dry run.** 1→2→3→2: slow2/fast3; slow3/fast3 → cycle.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How do you find the cycle entrance?

## 076. Reorder List

**Medium** · [Problem](https://leetcode.com/problems/reorder-list/) · [Compilable Java](java/P076.java)

**Approach and explanation.** Split after the middle, reverse the second half, then weave nodes alternately. Disconnect the halves first to avoid accidental cycles.

```java
void reorderList(ListNode head) {
  if (head == null) return;
  ListNode s = head, f = head;
  while (f.next != null && f.next.next != null) {
    s = s.next;
    f = f.next.next;
  }
  ListNode b = s.next;
  s.next = null;
  ListNode prev = null;
  while (b != null) {
    ListNode next = b.next;
    b.next = prev;
    prev = b;
    b = next;
  }
  ListNode a = head;
  b = prev;
  while (b != null) {
    ListNode an = a.next, bn = b.next;
    a.next = b;
    b.next = an;
    a = an;
    b = bn;
  }
}
```

**Dry run.** 1→2→3→4→5: halves1,2,3 and4,5; reverse5,4; weave1,5,2,4,3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why can the first half safely contain one extra node?

## 077. Remove Nth Node From End of List

**Medium** · [Problem](https://leetcode.com/problems/remove-nth-node-from-end-of-list/) · [Compilable Java](java/P077.java)

**Approach and explanation.** Start both pointers at a dummy node and advance one n steps. Moving them together until the leader reaches the last node places the follower before the deletion.

```java
ListNode removeNthFromEnd(ListNode head, int n) {
  ListNode d = new ListNode(0);
  d.next = head;
  ListNode fast = d, slow = d;
  for (int i = 0; i < n; i++) fast = fast.next;
  while (fast.next != null) {
    fast = fast.next;
    slow = slow.next;
  }
  slow.next = slow.next.next;
  return d.next;
}
```

**Dry run.** 1→2→3,n2: lead at2; move once to3, follower1; bypass2 →1→3.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How does the dummy handle deleting the head?

## 078. Copy List With Random Pointer

**Medium** · [Problem](https://leetcode.com/problems/copy-list-with-random-pointer/) · [Compilable Java](java/P078.java)

**Approach and explanation.** First allocate exactly one clone per original node in an identity map. A second pass translates both next and random edges through the map.

```java
Node copyRandomList(Node head) {
  Map<Node, Node> map = new IdentityHashMap<>();
  for (Node p = head; p != null; p = p.next) map.put(p, new Node(p.val));
  for (Node p = head; p != null; p = p.next) {
    map.get(p).next = map.get(p.next);
    map.get(p).random = map.get(p.random);
  }
  return map.get(head);
}
```

**Dry run.** A.next=B,A.random=B,B.random=A: allocate A′,B′ then connect translated edges.

**Time and space complexity.** O(n) time; O(n) space.

**Follow-up.** How can interleaving original and copied nodes avoid the map?

## 079. Add Two Numbers

**Medium** · [Problem](https://leetcode.com/problems/add-two-numbers/) · [Compilable Java](java/P079.java)

**Approach and explanation.** Add aligned reversed digits and the carry; emit sum%10 and propagate sum/10 until all inputs and carry are exhausted.

```java
ListNode addTwoNumbers(ListNode a, ListNode b) {
  ListNode d = new ListNode(0), t = d;
  int carry = 0;
  while (a != null || b != null || carry != 0) {
    int s = carry;
    if (a != null) {
      s += a.val;
      a = a.next;
    }
    if (b != null) {
      s += b.val;
      b = b.next;
    }
    t.next = new ListNode(s % 10);
    t = t.next;
    carry = s / 10;
  }
  return d.next;
}
```

**Dry run.** 2→4→3 +5→6→4: sums7,10,8 →7→0→8.

**Time and space complexity.** O(max(n,m)) time and output space; O(1) auxiliary.

**Follow-up.** What changes when digits are most significant first?

## 080. Find The Duplicate Number

**Medium** · [Problem](https://leetcode.com/problems/find-the-duplicate-number/) · [Compilable Java](java/P080.java)

**Approach and explanation.** Treat each value as the next index. The repeated value creates a reachable cycle entrance; Floyd detection and a second pointer phase locate it. Requires n+1 values in [1,n].

```java
int findDuplicate(int[] a) {
  int s = 0, f = 0;
  do {
    s = a[s];
    f = a[a[f]];
  } while (s != f);
  s = 0;
  while (s != f) {
    s = a[s];
    f = a[f];
  }
  return s;
}
```

**Dry run.** [1,3,4,2,2]: index path0→1→3→2→4→2; cycle entrance value2.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** Why is modifying the array unnecessary?

## 081. Reverse Linked List II

**Medium** · [Problem](https://leetcode.com/problems/reverse-linked-list-ii/) · [Compilable Java](java/P081.java)

**Approach and explanation.** Keep the predecessor of the reversal range fixed. Repeatedly extract the node after the range tail and insert it at the front.

```java
ListNode reverseBetween(ListNode head, int left, int right) {
  ListNode d = new ListNode(0);
  d.next = head;
  ListNode p = d;
  for (int i = 1; i < left; i++) p = p.next;
  ListNode tail = p.next;
  for (int i = 0; i < right - left; i++) {
    ListNode x = tail.next;
    tail.next = x.next;
    x.next = p.next;
    p.next = x;
  }
  return d.next;
}
```

**Dry run.** 1→2→3→4→5, left2,right4: move3 before2, then4 before3 →1→4→3→2→5.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you reverse ranges repeatedly in one pass?

## 082. Design Circular Queue

**Medium** · [Problem](https://leetcode.com/problems/design-circular-queue/) · [Compilable Java](java/P082.java)

**Approach and explanation.** Store a circular head index and current size. The next insertion slot is (head+size)%capacity.

```java
class MyCircularQueue {
  int[] a;
  int head, size;

  public MyCircularQueue(int k) {
    a = new int[k];
  }

  public boolean enQueue(int value) {
    if (isFull()) return false;
    a[(head + size) % a.length] = value;
    size++;
    return true;
  }

  public boolean deQueue() {
    if (isEmpty()) return false;
    head = (head + 1) % a.length;
    size--;
    return true;
  }

  public int Front() {
    return isEmpty() ? -1 : a[head];
  }

  public int Rear() {
    return isEmpty() ? -1 : a[(head + size - 1) % a.length];
  }

  public boolean isEmpty() {
    return size == 0;
  }

  public boolean isFull() {
    return size == a.length;
  }
}
```

**Dry run.** capacity3: enqueue1,2; dequeue1 makes head1; enqueue3,4 wraps slot0; rear4.

**Time and space complexity.** O(1) per operation; O(k) space.

**Follow-up.** Why is a size counter useful for distinguishing full and empty?

## 083. LRU Cache

**Medium** · [Problem](https://leetcode.com/problems/lru-cache/) · [Compilable Java](java/P083.java)

**Approach and explanation.** An access-order LinkedHashMap maintains least-recently-used to most-recently-used order. Both get and put refresh recency; evict the first key on overflow.

```java
class LRUCache {
  final int capacity;
  final LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>(16, .75f, true);

  public LRUCache(int capacity) {
    this.capacity = capacity;
  }

  public int get(int key) {
    return map.getOrDefault(key, -1);
  }

  public void put(int key, int value) {
    map.put(key, value);
    if (map.size() > capacity) map.remove(map.keySet().iterator().next());
  }
}
```

**Dry run.** capacity2: put1,put2,get1 → order2,1; put3 evicts2.

**Time and space complexity.** Expected O(1) per operation; O(capacity) space.

**Follow-up.** How would you implement this with a hash map and a doubly linked list?

## 084. LFU Cache

**Hard** · [Problem](https://leetcode.com/problems/lfu-cache/) · [Compilable Java](java/P084.java)

**Approach and explanation.** Map keys to value/frequency pairs and group keys by frequency in insertion order. Promotion updates frequency; eviction removes the oldest key in the minimum-frequency group.

```java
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
```

**Dry run.** capacity2: put1,put2,get1 makes freq1=2; put3 evicts key2 at frequency1.

**Time and space complexity.** Expected O(1) per operation; O(capacity) space.

**Follow-up.** Why must updating an existing value count as an access?

## 085. Merge K Sorted Lists

**Hard** · [Problem](https://leetcode.com/problems/merge-k-sorted-lists/) · [Compilable Java](java/P085.java)

**Approach and explanation.** Keep the current head of each nonempty list in a min heap. Extract the minimum and insert only its successor.

```java
ListNode mergeKLists(ListNode[] lists) {
  PriorityQueue<ListNode> q = new PriorityQueue<>(Comparator.comparingInt(x -> x.val));
  for (ListNode x : lists) if (x != null) q.add(x);
  ListNode d = new ListNode(0), t = d;
  while (!q.isEmpty()) {
    ListNode x = q.remove();
    if (x.next != null) q.add(x.next);
    t.next = x;
    t = x;
  }
  if (t != d) t.next = null;
  return d.next;
}
```

**Dry run.** [1→4,2→3]: heap1,2 → take1, insert4 → take2,insert3 →3→4.

**Time and space complexity.** O(N log(k+1)) time; O(k) space for N total nodes.

**Follow-up.** How does pairwise divide-and-conquer merging compare?

## 086. Reverse Nodes In K Group

**Hard** · [Problem](https://leetcode.com/problems/reverse-nodes-in-k-group/) · [Compilable Java](java/P086.java)

**Approach and explanation.** Check that k nodes remain, reverse exactly that block toward the following suffix, then reconnect its predecessor and advance to the old block head.

```java
ListNode reverseKGroup(ListNode head, int k) {
  ListNode d = new ListNode(0);
  d.next = head;
  ListNode before = d;
  while (true) {
    ListNode end = before;
    for (int i = 0; i < k && end != null; i++) end = end.next;
    if (end == null) break;
    ListNode after = end.next, p = after, cur = before.next, old = cur;
    while (cur != after) {
      ListNode next = cur.next;
      cur.next = p;
      p = cur;
      cur = next;
    }
    before.next = end;
    before = old;
  }
  return d.next;
}
```

**Dry run.** 1→2→3→4→5,k2: reverse1,2 then3,4; leave5 →2→1→4→3→5.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you also reverse an incomplete final group?
