

method CalculateFirstDigit(n: nat) returns (d: nat)
  requires n >= 0;  // Ensure that n is a non-negative number
  ensures d == FirstDigit(n);  // Ensure that d is the first digit of n
{
  var r := n;
  while r >= 10
    invariant r >= 0  // Invariant: r remains non-negative
    invariant r <= n  // Invariant: r remains less than or equal to n
  {
    r := r / 10;
  }
  d := r;

  assert IsDigit(d);  // Assertion: d is a digit
}

predicate IsDigit(n: nat)
{
  0 <= n < 10
}

function FirstDigit(n: nat): nat
{
  var r := n;
  while r >= 10
    invariant r >= 10
    decreases r
  {
    r := r/10;
  }
  return r;
}

method Main()
{
  var n := -325;
  var d := CalculateFirstDigit(-n);

  // Assertion to ensure that d is the first digit of -n
  assert d == FirstDigit(-n);

  // Assertion to ensure that d is 3
  assert d == 3;
}

