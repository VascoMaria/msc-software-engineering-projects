//Ex 2

method CalculateFirstDigit(n: nat) returns (d: nat)
  requires n >= 0  
  ensures d == FirstDigit(n) 
{
  var r := n;
  while r >= 10
    invariant 0 <= r <= n
    invariant FirstDigit(n) == FirstDigit(r) 
    
  {
    r := r / 10;
  }
  d := r;


  assert IsDigit(d);  
}


// 2.1
// Dafny's assertions are an integral part of formal verification, aiding in proving correctness, 
//while Java's assertions are primarily used for debugging and testing during software development.

predicate IsDigit(n: nat)
{
  0 <= n < 10
}

function FirstDigit(n: nat) : nat
 ensures n >= 0 
{
  if n < 10  then 
   n  
  else 
   FirstDigit(n / 10)
}


method Main()
{
  var n := -325;
  var d := CalculateFirstDigit(-n);

  
  assert d == FirstDigit(-n);
  
  assert -n == 325;
  
  assert d == 3;
}
