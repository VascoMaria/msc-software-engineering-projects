//exercise 10

//modeling an oven
//the oven has a start button, a door, a heating element, and an error indicator

  bool st = false;  /* start button pushed */
  bool cl = false;  /* door closed */
  bool err = false; /* error */
  bool ht = false;  /* heating */

  ltl door_open_not_heating1 {[](!cl implies !ht)}
  ltl door_open_not_heating2 {[](cl || !ht)} //equivalent to previous one
  ltl not_heat_until_door_closed_wrong1 {!ht W cl}  //once the door is closed (for the first time), no other restrictions apply
  ltl not_heat_until_door_closed2_wrong2 {[](!ht U cl)} // this forces the door to be closed infinitely often
  ltl not_heat_until_door_closed {[](!ht W cl)}

active proctype oven(){
  do
  :: !st && !cl && !err && !ht -> st = true; err = true  
  :: !cl && !ht -> cl = true 
  :: st && cl && err && !ht -> st = false; err = false 
  :: cl && !ht -> cl = false
  :: !st && cl && !err && !ht -> st = true
  :: st && cl && !err && !ht -> ht = true
  :: st && cl && !err && ht -> st = false
  :: !st && cl && !err && ht -> skip
  :: !st && cl && !err && ht -> ht = false
  :: !st && cl && !err && ht -> ht = false; cl = false
  od
}
