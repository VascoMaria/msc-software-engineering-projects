method Find(a: array2<int>, x: int) returns (r: nat, c: nat)
  requires a.Length0 > 0 && a.Length1 > 0
  requires ExistsInArray(a, x)
  requires forall m, n :: 0 <= m < a.Length0-1 && 0 <= n < a.Length1-1 ==> (
    a[m, n] <= a[m, n+1] &&  
    a[m, n] <= a[m+1, n] 
)
  requires forall m, n :: 0 <= m < a.Length0 && 0 <= n < a.Length1 && a[r, c] != x ==> a[m, n] >= x || a[m, n] < x
  ensures 0 <= r < a.Length0 && 0 <= c < a.Length1
  ensures a[r, c] == x  
  
{
  var rows := a.Length0;
  var cols := a.Length1;

  r := 0;
  c := cols - 1;
 

  while a[r, c] != x  
    invariant 0 <= r < rows && 0 <= c < cols 
    invariant forall m, n :: r <= m < rows && c <= n < cols && a[r, c] != x ==> a[m, n] >= x || a[m, n] < x
    invariant exists m,n :: r<= m < rows && 0<= n <=c && a[m,n] == x
    decreases rows - r + c
  {
    if a[r, c] < x {
      r := r + 1; 
    } else if a[r, c] > x{
      c := c - 1;
    } else if a[r,c] == x{
      return;
    }
  }

  assert a[r, c] == x; 
  
}

predicate ExistsInArray(a: array2<int>, x: int)
  reads a
{
  exists i, j :: 0 <= i < a.Length0 && 0 <= j < a.Length1 && a[i, j] == x
}