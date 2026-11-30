# Intervals

[Back to index](README.md)

## 221. Insert Interval

**Medium** · [Problem](https://leetcode.com/problems/insert-interval/) · [Compilable Java](java/P221.java)

**Approach and explanation.** Copy intervals strictly before the new one, merge every overlap into a growing interval, then append intervals strictly after it. Input intervals are sorted and disjoint.

```java
int[][] insert(int[][] intervals, int[] newInterval) {
  List<int[]> out = new ArrayList<>();
  int i = 0, start = newInterval[0], end = newInterval[1];
  while (i < intervals.length && intervals[i][1] < start) out.add(intervals[i++].clone());
  while (i < intervals.length && intervals[i][0] <= end) {
    start = Math.min(start, intervals[i][0]);
    end = Math.max(end, intervals[i++][1]);
  }
  out.add(new int[] {start, end});
  while (i < intervals.length) out.add(intervals[i++].clone());
  return out.toArray(new int[0][]);
}
```

**Dry run.** [[1,3],[6,9]],new[2,5]: merge first to[1,5],then append[6,9].

**Time and space complexity.** O(n) time and output space.

**Follow-up.** How would unsorted existing intervals change the prerequisites?

## 222. Merge Intervals

**Medium** · [Problem](https://leetcode.com/problems/merge-intervals/) · [Compilable Java](java/P222.java)

**Approach and explanation.** Sort by start. Each interval either extends the latest merged interval or starts a new disjoint interval. Touching endpoints overlap here.

```java
int[][] merge(int[][] intervals) {
  Arrays.sort(intervals, Comparator.comparingInt(x -> x[0]));
  List<int[]> out = new ArrayList<>();
  for (int[] x : intervals) {
    if (out.isEmpty() || out.get(out.size() - 1)[1] < x[0]) out.add(x.clone());
    else out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], x[1]);
  }
  return out.toArray(new int[0][]);
}
```

**Dry run.** [[1,3],[2,6],[8,10]] →merge first two to[1,6],retain[8,10].

**Time and space complexity.** O(n log n) time; O(n) output and sorting space.

**Follow-up.** How do half-open interval semantics change touching endpoints?

## 223. Non Overlapping Intervals

**Medium** · [Problem](https://leetcode.com/problems/non-overlapping-intervals/) · [Compilable Java](java/P223.java)

**Approach and explanation.** Maximize retained intervals by choosing earliest finishing intervals. Any interval beginning before the retained end must be removed. Touching endpoints are compatible.

```java
int eraseOverlapIntervals(int[][] intervals) {
  Arrays.sort(intervals, Comparator.comparingInt(x -> x[1]));
  int end = Integer.MIN_VALUE, removed = 0;
  for (int[] x : intervals)
    if (x[0] < end) removed++;
    else end = x[1];
  return removed;
}
```

**Dry run.** [1,2],[2,3],[1,3]: retain first two,remove[1,3] →1.

**Time and space complexity.** O(n log n) time; O(log n) sorting stack.

**Follow-up.** How does assigning different removal costs require weighted interval scheduling?

## 224. Meeting Rooms

**Easy** · [Problem](https://leetcode.com/problems/meeting-rooms/) · [Compilable Java](java/P224.java)

**Approach and explanation.** Sort meetings by start and test adjacent meetings for overlap. A start equal to the previous end is allowed.

```java
boolean canAttendMeetings(int[][] intervals) {
  Arrays.sort(intervals, Comparator.comparingInt(x -> x[0]));
  for (int i = 1; i < intervals.length; i++)
    if (intervals[i][0] < intervals[i - 1][1]) return false;
  return true;
}
```

**Dry run.** [0,10],[10,20] →true;[0,10],[9,20] →false.

**Time and space complexity.** O(n log n) time; O(log n) sorting stack.

**Follow-up.** What if each meeting needs a cleanup buffer?

## 225. Meeting Rooms II

**Medium** · [Problem](https://leetcode.com/problems/meeting-rooms-ii/) · [Compilable Java](java/P225.java)

**Approach and explanation.** Process starts in sorted order, removing all ended meetings from a min heap. The maximum number of simultaneously active meetings is the required room count.

```java
int minMeetingRooms(int[][] intervals) {
  Arrays.sort(intervals, Comparator.comparingInt(x -> x[0]));
  PriorityQueue<Integer> ends = new PriorityQueue<>();
  int best = 0;
  for (int[] x : intervals) {
    while (!ends.isEmpty() && ends.peek() <= x[0]) ends.remove();
    ends.add(x[1]);
    best = Math.max(best, ends.size());
  }
  return best;
}
```

**Dry run.** [0,30],[5,10],[15,20]: at5 two active; at15 remove10 then add20 →still2.

**Time and space complexity.** O(n log n) time; O(n) space.

**Follow-up.** How can sorted start/end arrays replace the heap?

## 226. Meeting Rooms III

**Hard** · [Problem](https://leetcode.com/problems/meeting-rooms-iii/) · [Compilable Java](java/P226.java)

**Approach and explanation.** Maintain free rooms by room number and busy rooms by end time then room number. Release all available rooms before each meeting; if none is free, delay the meeting until the earliest room finishes.

```java
int mostBooked(int n, int[][] meetings) {
  Arrays.sort(meetings, Comparator.comparingInt(x -> x[0]));
  PriorityQueue<Integer> free = new PriorityQueue<>();
  for (int i = 0; i < n; i++) free.add(i);
  PriorityQueue<long[]> busy =
      new PriorityQueue<>(
          (a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));
  int[] count = new int[n];
  for (int[] m : meetings) {
    while (!busy.isEmpty() && busy.peek()[0] <= m[0]) free.add((int) busy.remove()[1]);
    int room;
    long end;
    if (!free.isEmpty()) {
      room = free.remove();
      end = m[1];
    } else {
      long[] x = busy.remove();
      room = (int) x[1];
      end = x[0] + m[1] - (long) m[0];
    }
    count[room]++;
    busy.add(new long[] {end, room});
  }
  int best = 0;
  for (int i = 1; i < n; i++) if (count[i] > count[best]) best = i;
  return best;
}
```

**Dry run.** n2,[[0,10],[1,5],[2,7],[3,4]]: rooms0,1; third delayed in1 to5..10; fourth chooses0 at10; counts tie2 →room0.

**Time and space complexity.** O(m log m+m log n+n) time; O(m+n) space.

**Follow-up.** Why must end times use long after repeated delays?

## 227. Minimum Interval to Include Each Query

**Hard** · [Problem](https://leetcode.com/problems/minimum-interval-to-include-each-query/) · [Compilable Java](java/P227.java)

**Approach and explanation.** Sort queries while retaining original indices. Add intervals whose starts are eligible to a heap ordered by length; discard expired heap tops. The shortest surviving top covers the query.

```java
int[] minInterval(int[][] intervals, int[] queries) {
  Arrays.sort(intervals, Comparator.comparingInt(x -> x[0]));
  Integer[] order = new Integer[queries.length];
  for (int i = 0; i < order.length; i++) order[i] = i;
  Arrays.sort(order, Comparator.comparingInt(i -> queries[i]));
  int[] out = new int[queries.length];
  PriorityQueue<int[]> q = new PriorityQueue<>(Comparator.comparingInt(x -> x[0]));
  int i = 0;
  for (int index : order) {
    int x = queries[index];
    while (i < intervals.length && intervals[i][0] <= x) {
      int[] e = intervals[i++];
      q.add(new int[] {e[1] - e[0] + 1, e[1]});
    }
    while (!q.isEmpty() && q.peek()[1] < x) q.remove();
    out[index] = q.isEmpty() ? -1 : q.peek()[0];
  }
  return out;
}
```

**Dry run.** intervals[1,4],[2,3],queries2,4: at2 choose length2; at4 discard[2,3],choose length4 →[2,4].

**Time and space complexity.** O((n+q) log(n+q)) time; O(n+q) space.

**Follow-up.** Why is it safe to leave expired non-top intervals in the heap temporarily?
