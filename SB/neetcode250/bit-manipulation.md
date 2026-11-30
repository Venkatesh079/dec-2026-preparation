# Bit Manipulation

[Back to index](README.md)

## 241. Single Number

**Easy** · [Problem](https://leetcode.com/problems/single-number/) · [Compilable Java](java/P241.java)

**Approach and explanation.** XOR cancels equal pairs and leaves the unique unpaired value.

```java
int singleNumber(int[] nums) {
  int ans = 0;
  for (int x : nums) ans ^= x;
  return ans;
}
```

**Dry run.** [4,1,2,1,2]:4^1^2^1^2=4.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** What changes if every repeated value occurs three times?

## 242. Number of 1 Bits

**Easy** · [Problem](https://leetcode.com/problems/number-of-1-bits/) · [Compilable Java](java/P242.java)

**Approach and explanation.** n&(n−1) clears the lowest set bit, so each loop counts exactly one one-bit, including for a negative Java int interpreted as 32 bits.

```java
int hammingWeight(int n) {
  int count = 0;
  while (n != 0) {
    n &= n - 1;
    count++;
  }
  return count;
}
```

**Dry run.** 101100 →101000 →100000 →0: three iterations.

**Time and space complexity.** O(k) time for k set bits, at most32; O(1) space.

**Follow-up.** How would you count bits for a long?

## 243. Counting Bits

**Easy** · [Problem](https://leetcode.com/problems/counting-bits/) · [Compilable Java](java/P243.java)

**Approach and explanation.** Removing the lowest binary digit gives i/2; its bit count plus the removed low bit gives the answer for i.

```java
int[] countBits(int n) {
  int[] out = new int[n + 1];
  for (int i = 1; i <= n; i++) out[i] = out[i >>> 1] + (i & 1);
  return out;
}
```

**Dry run.** 0..5:0,1,1,2,1,2.

**Time and space complexity.** O(n) time; O(n) output space, O(1) auxiliary.

**Follow-up.** What alternative recurrence follows from clearing the lowest set bit?

## 244. Add Binary

**Easy** · [Problem](https://leetcode.com/problems/add-binary/) · [Compilable Java](java/P244.java)

**Approach and explanation.** Add from right to left with a carry, append low bits to a builder, then reverse.

```java
String addBinary(String a, String b) {
  StringBuilder out = new StringBuilder();
  int i = a.length() - 1, j = b.length() - 1, carry = 0;
  while (i >= 0 || j >= 0 || carry > 0) {
    int sum = carry;
    if (i >= 0) sum += a.charAt(i--) - '0';
    if (j >= 0) sum += b.charAt(j--) - '0';
    out.append(sum & 1);
    carry = sum >>> 1;
  }
  return out.reverse().toString();
}
```

**Dry run.** 101+11: rightmost1+1 gives0,carry1; next0+1+1 gives0,carry1; next1+1 gives0,carry1 →1000.

**Time and space complexity.** O(m+n) time and output space.

**Follow-up.** How would you implement addition for an arbitrary base?

## 245. Reverse Bits

**Easy** · [Problem](https://leetcode.com/problems/reverse-bits/) · [Compilable Java](java/P245.java)

**Approach and explanation.** Consume exactly32 low bits using unsigned right shift; shift the output left and append each consumed bit.

```java
int reverseBits(int n) {
  int out = 0;
  for (int i = 0; i < 32; i++) {
    out = (out << 1) | (n & 1);
    n >>>= 1;
  }
  return out;
}
```

**Dry run.** Input1 has only bit0 set; after32 steps output has only bit31 set.

**Time and space complexity.** O(32)=O(1) time; O(1) space.

**Follow-up.** How could byte lookup tables accelerate repeated calls?

## 246. Missing Number

**Easy** · [Problem](https://leetcode.com/problems/missing-number/) · [Compilable Java](java/P246.java)

**Approach and explanation.** XOR all expected values0..n with all observed values. Every present value cancels, leaving the missing one.

```java
int missingNumber(int[] nums) {
  int ans = nums.length;
  for (int i = 0; i < nums.length; i++) ans ^= i ^ nums[i];
  return ans;
}
```

**Dry run.** [3,0,1]: (0^1^2^3)^(3^0^1)=2.

**Time and space complexity.** O(n) time; O(1) space.

**Follow-up.** How would you find two missing numbers?

## 247. Sum of Two Integers

**Medium** · [Problem](https://leetcode.com/problems/sum-of-two-integers/) · [Compilable Java](java/P247.java)

**Approach and explanation.** XOR adds bits without carry; shifted AND gives carry positions. Repeat until no carry remains. Java int arithmetic supplies the required 32-bit two’s-complement behavior.

```java
int getSum(int a, int b) {
  while (b != 0) {
    int carry = (a & b) << 1;
    a ^= b;
    b = carry;
  }
  return a;
}
```

**Dry run.** 3+5: xor6,carry2 →xor4,carry4 →xor0,carry8 →8.

**Time and space complexity.** O(32)=O(1) time; O(1) space.

**Follow-up.** How would you detect signed overflow?

## 248. Reverse Integer

**Medium** · [Problem](https://leetcode.com/problems/reverse-integer/) · [Compilable Java](java/P248.java)

**Approach and explanation.** Extract decimal digits and append them to the reversed integer. Check the multiplication/addition boundary before updating, so the solution uses only 32-bit arithmetic.

```java
int reverse(int x) {
  int out = 0;
  while (x != 0) {
    int d = x % 10;
    x /= 10;
    if (out > Integer.MAX_VALUE / 10 || (out == Integer.MAX_VALUE / 10 && d > 7)) return 0;
    if (out < Integer.MIN_VALUE / 10 || (out == Integer.MIN_VALUE / 10 && d < -8)) return 0;
    out = out * 10 + d;
  }
  return out;
}
```

**Dry run.** 123→3→32→321;1534236469 would overflow →0.

**Time and space complexity.** O(log10 |x|) time; O(1) space.

**Follow-up.** Why are final positive and negative digit limits7 and−8?

## 249. Bitwise AND of Numbers Range

**Medium** · [Problem](https://leetcode.com/problems/bitwise-and-of-numbers-range/) · [Compilable Java](java/P249.java)

**Approach and explanation.** Only the common binary prefix survives AND across a consecutive range. Shift both endpoints until equal, then restore the removed zero suffix. Requires nonnegative endpoints.

```java
int rangeBitwiseAnd(int left, int right) {
  int shift = 0;
  while (left != right) {
    left >>>= 1;
    right >>>= 1;
    shift++;
  }
  return left << shift;
}
```

**Dry run.** 5=101,7=111: shift→10/11→1/1; restore two zeros→100=4.

**Time and space complexity.** O(31)=O(1) time; O(1) space for int inputs.

**Follow-up.** Why does crossing a bit boundary force every lower bit to zero?

## 250. Minimum Array End

**Medium** · [Problem](https://leetcode.com/problems/minimum-array-end/) · [Compilable Java](java/P250.java)

**Approach and explanation.** Every array element must contain all set bits of x. Enumerate eligible numbers by depositing bits of n−1 into the zero-bit positions of x; the nth number is the smallest possible last element.

```java
long minEnd(int n, int x) {
  long result = x, remaining = n - 1L;
  for (int bit = 0; remaining > 0; bit++)
    if ((result & (1L << bit)) == 0) {
      if ((remaining & 1) != 0) result |= 1L << bit;
      remaining >>>= 1;
    }
  return result;
}
```

**Dry run.** n3,x4(100): deposit2(10) into zero positions0,1 →110=6; sequence4,5,6 has AND4.

**Time and space complexity.** O(log x+log n) bit scans; O(1) space.

**Follow-up.** Why does direct addition fail when x already has set bits?
