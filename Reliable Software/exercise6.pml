//////////////////////////////	
// LTL properties 
//////////////////////////////	

//ltl mutex1 {always (critical <= 1)}
ltl absence_starvation {[]<>(P[0]@Critical)}
ltl absence_starvationSF { ([]<> enabled(0) -> []<> _last == 0) -> []<>P[0]@Critical }

//////////////////////////////	
// Model
//////////////////////////////

/*---- aux defs  ----*/

inline wait(s){
	atomic { s > 0; s-- }
}

inline signal(s){
	s++;
}

/*---- global vars  ----*/

byte sem = 1;

//ghost
//byte critical = 0;

/*---- processes  ----*/

active [3] proctype P() {

NonCritical:
	do ::
		wait(sem)
Critical:	
		//critical ++;
		/* critical section */
		//assert (critical == 1);
		//critical --;
		signal(sem)
  	od
}

/*
spin -a exercise9.pml; gcc -o pan pan.c; ./pan -a -f -N btrue
spin -a exercise9.pml; gcc -DSAFETY -o pan pan.c; ./pan -N xalways
*/

/*
*** Mutual exclusion: v1
 - add ghost var critical, assignements and assert int the critical section

$ spin -a exercise9.pml
$ gcc -o pan pan.c
$ ./pan

Look for
	pan:1: assertion violated YYY (at depth XXX)
------
	No assertion violations found. The mutual exclusion property holds.

*** Mutual exclusion: v2
 - add ghost var critical and assignements
 - add LTL formula mutex, written in terms of this var
 - note this formula specifies an invariant and, hence, is a safety property

$ spin -a  exercise9.pml
$ gcc -DSAFETY -o pan pan.c
$ ./pan -N mutex

Look for
	pan:1: assertion violated YYY (at depth XXX)
------
	No assertion violations found. The mutual exclusion property holds.

*** Absence of deadlocks, i.e., states where all processes are blocked
 - no need to do anything else

Look for
	pan:invalid end state (at depth XXX)
------
	No invalid end states found. No deadlocks are possible.

*** Absence of starvation
 - add LTL formula absence_starvation, written in terms of the label Critical
 - note this formula specifies a liveness property

>>> first attempt

$ spin -a exercise9.pml
$ gcc -o pan pan.
$ ./pan -a -N absence_starvation

Look for
	pan:1: acceptance cycle (at depth XX)
	pan: wrote exercise9.pml.trail
------
	Spin finds an acceptance cycle, i.e., a run where the property is violated, 
	and P0 indeed starves. 

	Looking at the trail, we see that the counter example is again a computation 
	in which P0 is waiting for acquiring the semphore but P1/P2 are the ones that get it.

>> second attempt 
	ask Spin to verify the property under the assumption of weak fairness, i.e.,
	under the assumption that every process that has a statement continously enabled 
	will eventually be executed. This is done by adding the -f flag to the command line.

$ spin -a exercise9.pml
$ gcc -o pan pan.c
$ ./pan -a -f -N absence_starvation

Look for
	pan:1: acceptance cycle (at depth XX)
	pan: wrote exercise9.pml.trail
------
	Spin finds an acceptance cycle, i.e., a run where the property is violated, 
	and P0 indeed starves, even under the assumption of weakness fairness. 
	
	Looking at the trail, we see that the counter example is again a computation 
	in which P0 is waiting for acquiring the semphore but P1/P2 are the ones that get it.
	
	This computation is not ruled out by weak fairness, because P0 is not continously enabled.
	Every time the semaphore is acquired by P1 or P2, P0 @ wait(sem) becomes not enabled.

>> third attempt
	ask Spin to verify the property under the assumption of strong fairness, i.e.,
	under the assumption that every process that has a statement enabled infinitely 
	often will eventually be executed. 
	
	Since Spin does not have this option built in, we have to encode in in the formula itself.
	For this we write an implication, that only considers executions in which if P0 is 
	enabled infinitely often then executes infinitely often. This can be said as follows:
		 []<> enabled(0) -> []<> _last == 0)

	We verifiy the formula absence_starvationSF instead of absence_starvation.

	$ gcc -DNOREDUCE -o pan pan.c
	$ ./pan -a -N absence_starvationSF

Look for
	pan:1: acceptance cycle (at depth XX)
	pan: wrote exercise9.pml.trail
------
	This used to work fine. Recent changes in the ISO lead to the following compilation error: 
	call to undeclared function 'enabled'; ISO C99 and later do not support implicit function 
	declarations [-Wimplicit-function-declaration]
	
*/
