mtype:msg = {CLICK}
mtype:lampstates = {OFF, BRIGHT, DIM}

active proctype User(){
    do::
    
}

chan button = [2] of {bit}
active proctype Lamp() {
    mtype: lampstates state = OFF;

    do :: 
    atomic{
        button?CLICK;
        if
        ::state == OFF -> state = DIM;
        ::state == OFF -> state = OFF;
        ::state == OFF -> state = BRIGHT;
        ::state == BRIGHT -> state = OFF;
        fi
    }
    od

}