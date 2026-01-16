/*
   Software Reliability Course
   Masters Course on CSE
   Ciencias.ULisboa
   Fall 2023

   Assignment 3, Problem 1

   Instructor: Antonia Lopes
   Student: Vasco Maria 56374
   
   This model simulates a counting semaphore algorithm using Promela and Spin.
*/

//////////////////////////////  
// model parameters
//////////////////////////////

// number of processes
#ifndef  N
#define  N  2
#endif

// system capacity 
#ifndef  K
#define  K 3
#endif

//////////////////////////////  
// LTL properties 
////////////////////////////// 

ltl mutual_exclusion { [] (!(in_CS > 1)) }   
ltl progress { [] (((count == 0) && (S == 0)) -> (<> (S == 1))) }
ltl counting_semantics { [] (count <= K) }
ltl access_progress { [] (((S == 0) && (in_CS == 0)) -> (<> (S == 1))) }

//////////////////////////////  
// Algorithm
//////////////////////////////  

byte in_CS ; // Introduced for task1

int S = 1; // Binary semaphore S (initialized as 1)
int gate = 1; // Binary semaphore gate (initialized as 1)
int count = K; // Semaphore count

inline wait(semaphore) {
    atomic {
        if
        :: semaphore == 1 -> semaphore = 0;
        :: else -> skip;
        fi;
    }
}

inline signal(semaphore) {
    atomic {
        semaphore = 1;
    }
}

proctype Process1() {
    wait(gate);
    wait(S);

    count--;
    if
    :: count > 0 ->
        signal(gate);
        signal(S);
    :: else ->
        signal(S);
    fi;

    // Critical section
    
    atomic{
        in_CS++;
        assert(in_CS==1);
        in_CS--;
    }
    

    wait(S);
    count++;
    if
    :: count == 1 ->
        signal(gate);
        signal(S);
    :: else ->
        signal(S);
    fi;
}

init {
    atomic {
        int i = 0;
        do
        :: i < N -> run Process1(); i++;
        :: else -> break;
        od;
    }
}
