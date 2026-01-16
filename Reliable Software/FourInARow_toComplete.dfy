/*
   Software Reliability Course
   Masters Course on CSE
   Ciencias.ULisboa
   Fall 2023
   
   FourInARow, assignment 2, exercise 4
   
    ------------ IMPORTANT ------------------

   You need to equip FourInARow with a Property-based specification.
   Recall that these specifications are EXCLUSIVELY written in terms 
   of the observers of the class. Hence, the method contracts cannot
   use the fields of the class!
    -----------------------------------------

   Instructor: Antonia Lopes
   Student: TO COMPLETE
*/

/**
 * The pieces that we can place in the board
 * Notice that using a datatype here is simpler than using 
 * integer with complex invariants
*/
datatype Piece = X | O

/**
 * The possible states of a cell of the board.
*/
datatype Cell = Empty | filled(piece:Piece)

method CellToString(c: Cell) returns (s: string)
{
  if c == Empty
  {
    s := " ";
  } 
  else {
    if c.piece == X {
      s := "X";
    }
    else 
    {
      s:= "O";
    }
  }
}

 class FourInARow {

    // Number of rows.
    /* private */ var height : int
    // Number of columns.
    /* private */ var width : int
    // The game board.
    /* private */ const board : array2<Cell>
    // The filling level of the columns. 
    /* private */ const level : array<int>


// class invariant
  predicate Valid()
  {
    true //TODO: change me
  }


/** The observers of FourInARow objects **/

  //the number of columns of the board
  function Columns(): nat
  {
      this.width
  }

  //the number of lines of the board
  function Lines(): nat
  {
      this.height
  }
  
  // Whether the position of the board is filled with a piece
  predicate  IsFilled(row: nat, col: nat)
  {
      board[row-1,col-1] != Empty
  }

  // The piece that fills the position of the board
  function  GetPiece(row: nat, col: nat): Piece
  {
    board[row-1,col-1].piece  
  }

  // Whether there is a vertical win for the given piece (4 in a column)
  predicate VerticalWin(piece:Piece)
  {
    exists row, col :: 1 <= row <= Lines()-3 && 1 <= col <= Columns() && 
      IsFilled(row, col) && GetPiece(row, col) == piece && 
      IsFilled(row+1, col) && GetPiece(row, col) == piece && 
      IsFilled(row+2, col) && GetPiece(row, col) == piece &&
      IsFilled(row+3, col) && GetPiece(row, col) == piece 
  }

/** The constructor of a FourInARow object **/

constructor(w : int, h : int) 
{
  height := h;
  width := w;
  board := new Cell[h,w];
  level := new int[w];
  new;
  //Initially the board is empty
  forall(i,j | 0 <= i < height && 0 <= j < width){
    board[i,j] := Empty;
  }
  forall(i | 0 <= i < width) {
      level[i] := 0;
  } 
}

/** The modifiers of an objetc FourInARow **/

method Drop(piece : Piece, col : nat)
  {
    board[height - level[col - 1] - 1,col - 1] := filled(piece);
    level[col - 1] := level[col - 1] + 1;
  }


method BoardToString() returns (s: string)
    requires Valid()
    ensures Valid()
{
    s := "";
    for i:= 0 to height  {
      for j:= 0 to width {
        var aux := CellToString(board[i,j]);
        s := s + aux;
      }
      s := s + "\n";
    }
}
}


method Main () 
{
  var board := new FourInARow(4,4);     
  // assert (!board.IsFilled(1,1));     
  // assert (!board.IsFilled(2,2)); 
  // assert (!board.IsFilled(3,2));
  // assert !board.VerticalWin(X);
  // assert !board.VerticalWin(O); 
  board.Drop(X,2);
  // assert (!board.IsFilled(1,1));
  // assert (!board.IsFilled(2,1));
  // assert (!board.IsFilled(1,2));        
  // assert (!board.IsFilled(2,2));    
  // assert (!board.IsFilled(3,2));                   
  // assert !board.VerticalWin(X);
  // assert !board.VerticalWin(O); 
  board.Drop(X,2);
  // assert (!board.IsFilled(1,1));
  // assert (!board.IsFilled(2,1));
  // assert (!board.IsFilled(1,2));        
  // assert (!board.IsFilled(2,2));    
  // assert (board.IsFilled(3,2));                   
  // assert board.GetPiece(3,2) == X;
  // assert !board.VerticalWin(X);
  // assert !board.VerticalWin(O); 
  board.Drop(X,2);
  // assert (!board.IsFilled(1,1));
  // assert (!board.IsFilled(2,1));
  // assert (!board.IsFilled(1,2));    
  // assert (board.IsFilled(2,2));    
  // assert (board.IsFilled(3,2));                   
  // assert board.GetPiece(3,2) == X;
  // assert board.GetPiece(2,2) == X;
  // assert !board.VerticalWin(X);
  // assert !board.VerticalWin(O); 
  board.Drop(X,2);
  // assert board.VerticalWin(X);
  // assert !board.VerticalWin(O); 

  var auxS : string;
  auxS := board.BoardToString();
  print "---\n"+auxS+"---\n";
}