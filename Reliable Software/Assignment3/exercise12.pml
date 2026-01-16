/*
   Software Reliability Course
   Masters Course on CSE
   Ciencias.ULisboa
   Fall 2023

   Instructor: Antonia Lopes
*/


//////////////////////////////	
// LTL properties 
//////////////////////////////	

//IMPORTANT: DO NOT SPARE PARENTESIS!!!!

//If the user presses the button infinitely often 
//then the lamp is bright infinitely often

//nempty can not be used in ltl properties, so we added label @Press 
ltl p1 { ([]<>User@Press) -> ([]<>(Lamp:state == BRIGHT)) } 	//invalid

//If the user presses the button infinitely often 
//then the lamp is on infinitely often
ltl p1a { ([]<>User@Press) -> ([]<>(Lamp:state != OFF)) }   	//valid

//If from some point on the user never presses the button then, 
//from that point on, the lamp stays always off
ltl p2 { [](([]!User@Press) -> ([](Lamp:state == OFF))) }		//invalid
						
//////////////////////////////	
// Model
//////////////////////////////

/*---- global vars  ----*/

mtype:msg = { CLICK };
mtype:lampstates = { OFF, DIM, BRIGHT }

chan button = [2] of { mtype:msg };

/*---- processes  ----*/

active proctype User() {
	do 
	:: true -> 
Press:		button!CLICK;
	:: true -> skip;
	:: true -> break;
  	od
}

active proctype Lamp() {
	mtype:lampstates state = OFF;

	do	::	
		atomic{ 
		button?CLICK;
		if 
		:: state == OFF -> state = DIM;		
		:: state == DIM -> state = OFF;
		:: state == DIM -> state = BRIGHT;
		:: state == BRIGHT -> state = OFF;
		fi
		}
	od
}


// alternative model of Lamp
/*
proctype Lamp2() {
	mtype:lampstates state;

	Off:	atomic{
			state = OFF;
			button?CLICK;
			goto Dim;}

	Dim:	atomic{ 
			state = DIM;
			button?CLICK;
			if 
			:: goto Off;
			:: goto Bright;
			fi }

	Bright: atomic {
			state = BRIGHT;
			button?CLICK;
			goto Off } 
}
*/

/*
gcc  -DNOREDUCE -o pan pan.c
./pan -a -N p1 
State-vector 44 byte, depth reached 63, errors: 1

./pan -a -N p1a
State-vector 44 byte, depth reached 0, errors: 0

./pan -a -N p2
State-vector 44 byte, depth reached 5, errors: 1
*/
