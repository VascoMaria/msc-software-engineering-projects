/*
   Software Reliability Course
   Masters Course on CSE
   Ciencias.ULisboa
   Fall 2023

   Assignment 3, Problem XXX

   Instructor: Antonia Lopes
   Student: TO COMPLETE
   
  This model addresses bla bla bla.
  	-- Assumes bla bla 
  	-- ...
	-- 
  
*/

//////////////////////////////	
// model parameters
//////////////////////////////

// macros below define XX to have the value Y,
// unless a different value is defined on the command line 
// when Spin is invoked  
// $ spin -DXX=4 -a model.pml

// number of processes
#ifndef  N
#define  N  3
#endif

// system capacity 
#ifndef  K
#define  K 2
#endif


//////////////////////////////	
// LTL properties 
//////////////////////////////	

//symbol definitions

#define name expression

//properties 

// ltl name { formula }; // uncomment for task 1 


//////////////////////////////	
// Algorithm
//////////////////////////////	

// ghost vars
byte in_CS; //introduced for task1 

// global vars
...

// init, if required
init {
  atomic {
  	...	
  }
  ...
}

proctype P ... {
 
X:  
    ...

Y: 
	...
	
Z:
	...
  // assert exp // uncomment for task 1

W:
	...	
}



//////////////////////////////
//////////////////////////////
//////////////////////////////
// This is the excerpt of the model provided 
// for problem 2

// support communication between the semaphore and
// the processes it controls
chan req = [0] of {pid}; //request
chan grt = [0] of {pid}; //grant
chan rel = [0] of {pid}; //release


proctype Semaphore() {
  chan list = [N] of {pid}; //waiting processes (fifo)
  pid who;
  byte s = K;
  Start:
    if
    :: (nempty(list) && s > 0) ->
           list?who;
           grt!who;
           s--;
    :: (empty(list) || s == 0)
    fi;
    if
    :: req?who -> list!who;
    :: rel?who -> s++;
    fi;
    goto Start
}
