# Math & Geometry

[Back to index](README.md)

## 228. Excel Sheet Column Title

**Easy** · [Problem](https://leetcode.com/problems/excel-sheet-column-title/) · [Compilable Java](java/P228.java)

**Approach and explanation.** Spreadsheet letters form bijective base26 with digits1..26. Subtract one before taking each remainder so A corresponds to zero in the arithmetic.

```java
String convertToTitle(int columnNumber) {
  StringBuilder b = new StringBuilder();
  while (columnNumber > 0) {
    columnNumber--;
    b.append((char) ('A' + columnNumber % 26));
    columnNumber /= 26;
  }
  return b.reverse().toString();
}
```

**Dry run.** 28: decrement27 →remainder1=B,quotient1; decrement0 →A; reverse BA→AB.

**Time and space complexity.** O(log26 n) time and output space.

**Follow-up.** How would you convert a title back to a number?

## 229. Greatest Common Divisor of Strings

**Easy** · [Problem](https://leetcode.com/problems/greatest-common-divisor-of-strings/) · [Compilable Java](java/P229.java)

**Approach and explanation.** A common repeating unit exists only if concatenations commute. When they do, the greatest valid unit length is gcd of the two lengths.

```java
String gcdOfStrings(String a, String b) {
  if (!(a + b).equals(b + a)) return "";
  return a.substring(0, gcd(a.length(), b.length()));
}

int gcd(int a, int b) {
  while (b != 0) {
    int t = a % b;
    a = b;
    b = t;
  }
  return a;
}
```

**Dry run.** ABCABC and ABC commute; gcd(6,3)=3 →ABC.

**Time and space complexity.** O(n+m) time and temporary concatenation space.

**Follow-up.** How could you check periodic compatibility without concatenating?

## 230. Insert Greatest Common Divisors in Linked List

**Medium** · [Problem](https://leetcode.com/problems/insert-greatest-common-divisors-in-linked-list/) · [Compilable Java](java/P230.java)

**Approach and explanation.** For each original adjacent pair, insert a node holding their gcd and advance to the original successor, skipping the newly inserted node.

```java
ListNode insertGreatestCommonDivisors(ListNode head) {
  for (ListNode p = head; p != null && p.next != null; ) {
    ListNode next = p.next;
    int a = p.val, b = next.val;
    while (b != 0) {
      int t = a % b;
      a = b;
      b = t;
    }
    p.next = new ListNode(a);
    p.next.next = next;
    p = next;
  }
  return head;
}
```

**Dry run.** 18→6→10 becomes18→6(gcd)→6→2(gcd)→10.

**Time and space complexity.** O(n log M) time; O(n) new output nodes; O(1) auxiliary.

**Follow-up.** How would negative or zero values affect your gcd convention?

## 231. Transpose Matrix

**Easy** · [Problem](https://leetcode.com/problems/transpose-matrix/) · [Compilable Java](java/P231.java)

**Approach and explanation.** Swap row and column coordinates into a newly allocated matrix with reversed dimensions.

```java
int[][] transpose(int[][] matrix) {
  int[][] out = new int[matrix[0].length][matrix.length];
  for (int r = 0; r < matrix.length; r++)
    for (int c = 0; c < matrix[0].length; c++) out[c][r] = matrix[r][c];
  return out;
}
```

**Dry run.** [[1,2,3],[4,5,6]] →[[1,4],[2,5],[3,6]].

**Time and space complexity.** O(RC) time and output space; O(1) auxiliary.

**Follow-up.** When can transpose be performed in place?

## 232. Rotate Image

**Medium** · [Problem](https://leetcode.com/problems/rotate-image/) · [Compilable Java](java/P232.java)

**Approach and explanation.** Transpose the square matrix across its diagonal, then reverse each row to obtain a clockwise quarter-turn.

```java
void rotate(int[][] matrix) {
  int n = matrix.length;
  for (int r = 0; r < n; r++)
    for (int c = r + 1; c < n; c++) {
      int t = matrix[r][c];
      matrix[r][c] = matrix[c][r];
      matrix[c][r] = t;
    }
  for (int[] row : matrix)
    for (int l = 0, r = n - 1; l < r; l++, r--) {
      int t = row[l];
      row[l] = row[r];
      row[r] = t;
    }
}
```

**Dry run.** [[1,2],[3,4]] →[[1,3],[2,4]] →[[3,1],[4,2]].

**Time and space complexity.** O(n²) time; O(1) space.

**Follow-up.** How would a counterclockwise rotation differ?

## 233. Spiral Matrix

**Medium** · [Problem](https://leetcode.com/problems/spiral-matrix/) · [Compilable Java](java/P233.java)

**Approach and explanation.** Maintain four unvisited boundaries. Traverse top, right, bottom, and left, shrinking each boundary and checking whether the opposite side remains.

```java
List<Integer> spiralOrder(int[][] matrix) {
  List<Integer> out = new ArrayList<>();
  int top = 0, bottom = matrix.length - 1, left = 0, right = matrix[0].length - 1;
  while (top <= bottom && left <= right) {
    for (int c = left; c <= right; c++) out.add(matrix[top][c]);
    top++;
    for (int r = top; r <= bottom; r++) out.add(matrix[r][right]);
    right--;
    if (top <= bottom) {
      for (int c = right; c >= left; c--) out.add(matrix[bottom][c]);
      bottom--;
    }
    if (left <= right) {
      for (int r = bottom; r >= top; r--) out.add(matrix[r][left]);
      left++;
    }
  }
  return out;
}
```

**Dry run.** [[1,2,3],[4,5,6]]: top1,2,3;right6;bottom5,4 →[1,2,3,6,5,4].

**Time and space complexity.** O(RC) time and output space; O(1) auxiliary.

**Follow-up.** How would you generate a spiral matrix instead?

## 234. Set Matrix Zeroes

**Medium** · [Problem](https://leetcode.com/problems/set-matrix-zeroes/) · [Compilable Java](java/P234.java)

**Approach and explanation.** Use the first row and column as markers for zeroed rows and columns. Save whether those marker regions originally contained zeros before overwriting them.

```java
void setZeroes(int[][] a) {
  boolean row = false, col = false;
  for (int x : a[0]) if (x == 0) row = true;
  for (int[] r : a) if (r[0] == 0) col = true;
  for (int r = 1; r < a.length; r++)
    for (int c = 1; c < a[0].length; c++) if (a[r][c] == 0) a[r][0] = a[0][c] = 0;
  for (int r = 1; r < a.length; r++)
    for (int c = 1; c < a[0].length; c++) if (a[r][0] == 0 || a[0][c] == 0) a[r][c] = 0;
  if (row) Arrays.fill(a[0], 0);
  if (col) for (int[] r : a) r[0] = 0;
}
```

**Dry run.** [[1,0],[3,4]]: mark row0 and column1; clear column1 then original-zero first row →[[0,0],[3,0]].

**Time and space complexity.** O(RC) time; O(1) space.

**Follow-up.** Why must marker discovery finish before clearing the interior?

## 235. Happy Number

**Easy** · [Problem](https://leetcode.com/problems/happy-number/) · [Compilable Java](java/P235.java)

**Approach and explanation.** Repeated digit-square sums eventually reach1 or repeat a state. Floyd’s slow/fast cycle detection distinguishes those outcomes without a set.

```java
boolean isHappy(int n) {
  int slow = n, fast = n;
  do {
    slow = next(slow);
    fast = next(next(fast));
  } while (slow != fast);
  return slow == 1;
}

int next(int n) {
  int sum = 0;
  while (n > 0) {
    int d = n % 10;
    sum += d * d;
    n /= 10;
  }
  return sum;
}
```

**Dry run.** 19→82→68→100→1 →true;2 eventually enters a non-1 cycle →false.

**Time and space complexity.** O(log n) initial digit work plus a bounded-state tail for fixed-width input; O(1) space.

**Follow-up.** Why do digit-square sums eventually enter a bounded range?

## 236. Plus One

**Easy** · [Problem](https://leetcode.com/problems/plus-one/) · [Compilable Java](java/P236.java)

**Approach and explanation.** Propagate the carry from the last digit. A non-nine absorbs it immediately; if every digit is nine, return a new array with a leading one.

```java
int[] plusOne(int[] digits) {
  for (int i = digits.length - 1; i >= 0; i--) {
    if (digits[i] < 9) {
      digits[i]++;
      return digits;
    }
    digits[i] = 0;
  }
  int[] out = new int[digits.length + 1];
  out[0] = 1;
  return out;
}
```

**Dry run.** [1,2,9]→[1,3,0];[9,9]→[1,0,0].

**Time and space complexity.** O(n) worst-case time; O(1) auxiliary excluding possible O(n) new output.

**Follow-up.** How would adding an arbitrary integer change carry handling?

## 237. Roman to Integer

**Easy** · [Problem](https://leetcode.com/problems/roman-to-integer/) · [Compilable Java](java/P237.java)

**Approach and explanation.** A symbol smaller than its following symbol is subtractive; all other symbols are additive. Assumes a valid Roman numeral under the problem constraints.

```java
int romanToInt(String s) {
  Map<Character, Integer> value =
      Map.of('I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000);
  int ans = 0;
  for (int i = 0; i < s.length(); i++) {
    int x = value.get(s.charAt(i));
    ans += i + 1 < s.length() && x < value.get(s.charAt(i + 1)) ? -x : x;
  }
  return ans;
}
```

**Dry run.** MCMIV:1000−100+1000−1+5=1904.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you validate noncanonical numerals such as IIV?

## 238. Pow(x, n)

**Medium** · [Problem](https://leetcode.com/problems/powx-n/) · [Compilable Java](java/P238.java)

**Approach and explanation.** Exponentiation by squaring multiplies the result only for set exponent bits and squares the base each round. Widen the exponent before negating Integer.MIN_VALUE.

```java
double myPow(double x, int n) {
  long e = n;
  if (e < 0) {
    x = 1 / x;
    e = -e;
  }
  double result = 1;
  while (e > 0) {
    if ((e & 1) != 0) result *= x;
    x *= x;
    e >>= 1;
  }
  return result;
}
```

**Dry run.** 2^10: bits1010 multiply4 then256 →1024.

**Time and space complexity.** O(log |n|) time; O(1) space.

**Follow-up.** How would modular exponentiation avoid huge numeric results?

## 239. Multiply Strings

**Medium** · [Problem](https://leetcode.com/problems/multiply-strings/) · [Compilable Java](java/P239.java)

**Approach and explanation.** Multiply every decimal digit pair into their positional slots and carry toward the left. Skip leading zero slots when producing the string.

```java
String multiply(String a, String b) {
  int[] out = new int[a.length() + b.length()];
  for (int i = a.length() - 1; i >= 0; i--)
    for (int j = b.length() - 1; j >= 0; j--) {
      int p = i + j + 1, sum = out[p] + (a.charAt(i) - '0') * (b.charAt(j) - '0');
      out[p] = sum % 10;
      out[p - 1] += sum / 10;
    }
  StringBuilder s = new StringBuilder();
  for (int x : out) if (x != 0 || s.length() > 0) s.append(x);
  return s.length() == 0 ? "0" : s.toString();
}
```

**Dry run.** 12×34: digit products accumulate into[0,4,0,8] →408.

**Time and space complexity.** O(mn) time; O(m+n) space.

**Follow-up.** How would chunking into larger-base limbs improve constants?

## 240. Detect Squares

**Medium** · [Problem](https://leetcode.com/problems/detect-squares/) · [Compilable Java](java/P240.java)

**Approach and explanation.** For each stored point sharing the query’s x coordinate, use its vertical distance as a square side. Multiply multiplicities of that point and the two required points in each horizontal direction.

```java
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
```

**Dry run.** add(3,10),(11,2),(3,2); query(11,10): vertical partner(11,2),other corners(3,10),(3,2) →1.

**Time and space complexity.** Add expected O(1); count O(U) for U distinct points; O(U) space.

**Follow-up.** How could grouping points by x reduce count scans?
