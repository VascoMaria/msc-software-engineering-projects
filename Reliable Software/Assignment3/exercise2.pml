    /*
    Software Reliability Course
    Masters Course on CSE
    Ciencias.ULisboa
    Fall 2023

    Assignment 3, Problem 2

    Instructor: Antonia Lopes
    Student: Vasco Maria 56374

    
    */

    //////////////////////////////
    //////////////////////////////
    //////////////////////////////
    // This is the excerpt of the model provided 
    // for problem 2


    //////////////////////////////  
    // LTL properties 
    ////////////////////////////// 

    ltl p1 { [] ((empty(list) || len(list) <= N - K) && s >= 0) }

    ltl p2 { [] (((exists list) || s > 0) -> <> (exists grt)) }

    ltl p3 { [] (req -> <> grt) }

    ltl p4 { [] (req -> [] ([]!req || <> grt)) }



    // support communication between the semaphore and
    // the processes it controls
    chan req = [0] of {pid}; //request
    chan grt = [0] of {pid}; //grant
    chan rel = [0] of {pid}; //release

    int K = 2; // Maximum number of users the system can handle simultaneously
    int N = 3; // Total number of users

    // Semaphore process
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

    // Inline definitions for wait and signal operations
    inline wait(pid user_pid) {
        req ! user_pid; // Envia solicitação para o semáforo
        do
        :: grt ? whichID;           
        :: (whichID==user_pid) -> break
        od;
    }


    inline signal(pid user_pid) {
        rel ! user_pid;  // Enviar mensagem para liberar o recurso
    }


    // User processes
    proctype User(int id) {
        do
        :: true ->
            printf("User %d is doing their business\n", id);
            // Simulating user work
            atomic {
                wait(id); 
                printf("User %d got access to the system\n", id);
                signal(id); 
            }
        od;
    }

    // Initializing Semaphore process
    init {
        run Semaphore();
        int i = 0;
        do
        :: i < N -> run User(i); i++;
        :: else -> break;
        od;
    }