package sut;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

public class equalGacc {
	
	//Select and apply one Logic-based test coverage for method equals, justify your option
	//Vasco Maria 56374
	
	/*
     * predicates and clauses
     * 
     * p1: c1 || c2 && c3     c1: this == other; c2:other instanceof NTree; c3: equalTrees(this, ((NTree<T>) other));
     * p2: c4                 c4: one == other;
     * p3: c5 && c6            c5: one != null; c6: other != null;
     * p4: c7 && c8             c7: it1.hasNext(); c8: it2.hasNext();
     * p5: c9                 c9: !it1.next().equals(it2.next());
     * p6: c10 && c11         c10: !it1.hasNext(); c11: !it2.hasNext();
     */
    
    /*
     * determination
     * 
     * d(c1) = !(c2 && c3) <=> !other instanceof NTree || !equalTrees(this, ((NTree<T>) other)))
     * d(c2) = !c1 && c3 <==> !this == other && equalTrees(this, ((NTree<T>) other)))
     * d(c3) = !c1 && c2 <==> !this == other && other instanceof NTree
     * d(c4) = true
     * d(c5) = c6 <==> other != null
     * d(c6) = c5 <==> one != null
     * d(c7) = c8 <==> it2.hasNext()
     * d(c8) = c7 <==> it1.hasNext()
     * d(c9) = true
     * d(c10) = c11 <==> !it2.hasNext()
     * d(c11) = c10 <==> !it1.hasNext()
     */	

	/*
	 * gacc 
	 * 
	 *  c1 && d(c1) <==> this == other && !other instanceof NTree || !equalTrees(this, ((NTree<T>) other)))
	 * !c1 && d(c1) <==> !(this == other) && !other instanceof NTree || !equalTrees(this, ((NTree<T>) other)))
	 *
	 *  c2 && d(c2) <==> other instanceof NTree &&!this == other && equalTrees(this, ((NTree<T>) other)))
	 * !c2 && d(c2) <==> !(other instanceof) NTree &&!this == other && equalTrees(this, ((NTree<T>) other)))
	 *
	 *  c3 && d(c3) <==> equalTrees(this, ((NTree<T>) other)) && !this == other && other instanceof NTree
	 * !c3 && d(c3) <==> !(equalTrees(this, ((NTree<T>) other))) && !this == other && other instanceof NTree
	 *
	 *  c4 && d(c4) <==> one == other && true
	 * !c4 && d(c4) <==> !(one == other) && true
	 *
	 *  c5 && d(c5) <==> one != null && other != null
	 * !c5 && d(c5) <==> !(one != null) && other != null
	 *
	 *  c6 && d(c6) <==> other != null && one != null
	 * !c6 && d(c6) <==> !(other != null) && one != null
	 *
	 *  c7 && d(c7) <==> it1.hasNext() && it2.hasNext()
	 * !c7 && d(c7) <==> !(it1.hasNext()) && it2.hasNext()
	 *
	 *  c8 && d(c8) <==> it2.hasNext() && it1.hasNext()
	 * !c8 && d(c8) <==> !(it2.hasNext()) && it1.hasNext()
	 *
	 *  c9 && d(c9) <==> !it1.next().equals(it2.next()) && true
	 * !c9 && d(c9) <==> !(!it1.next().equals(it2.next())) && true
	 *
	 *  c10 && d(c10) <==> !it1.hasNext() && !it2.hasNext()
	 * !c10 && d(c10) <==> !(!it1.hasNext()) && !it2.hasNext()
	 *
	 *  c11 && d(c11) <==> !it2.hasNext() && !it1.hasNext()
	 * !c11 && d(c11) <==> !(!it2.hasNext()) && !it1.hasNext()
	 */
	
	
	@Test
    public void testEquals_C1_true() {
        // c1 && d(c1) => true 
		ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertTrue(tree1.equals(tree1));
    }
	
	@Test
	public void testEquals_C1_false() {
		// !c1 && d(c1) => true
		ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
		assertFalse(tree1.equals(new Object())); 
	}
	
	@Test
	public void testEquals_C2_true() {
		// c2 && d(c2) => true
		ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
		ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
		assertTrue(tree1.equals(tree2));
	}

    @Test
    public void testEquals_C2_false() {
        // !c2 && d(c2) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertFalse(tree1.equals("Não é uma tree"));
    }
    
    @Test
    public void testEquals_C3_true() {
        // c3 && d(c3) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
    	ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(59, 39), 4);
        assertTrue(tree1.equals(tree2));
    }
    
    @Test
    public void testEquals_C4_true() {
        // c4 && d(c4) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertTrue(tree1.equals(tree1));
    }

    @Test
    public void testEquals_C4_false() {
        // !c4 && d(c4) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(17, 85), 4)));
    }

    @Test
    public void testEquals_C5_true() {
        // c5 && d(c5) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertTrue(tree1.equals(new ArrayNTree<>(Arrays.asList(59,39), 4)));
    }

    @Test
    public void testEquals_C5_false() {
    	//c5: one != null
    	//d(c5) = c6 <==> other != null
        // !c5 && d(c5) => true
    	assertThrows(NullPointerException.class, () -> {
    		ArrayNTree<Integer> tree1 =new ArrayNTree<>(Arrays.asList(), 4);
    		tree1.equals(new ArrayNTree<>(Arrays.asList(59,39), 4));
    	});
    }
    
    
    //c6: other != null
    //d(c6) = c5 <==> one != null
    
    @Test
    public void testEquals_C6_true() {
        // c6 && d(c6) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(17, 85), 4)));
    }

    @Test
    public void testEquals_C6_false() {
        // !c6 && d(c6) => true
        assertFalse(new ArrayNTree<>(Arrays.asList(39, 59), 4).equals(null));
    }
    
    //c7: it1.hasNext()
    //d(c7) = c8 <==> it2.hasNext()
	
    @Test
    public void testEquals_C7_C8_C9_C10_C11() {
        // c7 && d(c7) => true
    	// c8 && d(c8) => true
    	// c9 && d(c9) => true
    	// c10 && d(c10) => true
    	// c11 && d(c11) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
    	ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertTrue(tree1.equals(tree2));
    }

    @Test
    public void testEquals_C7_false() {
        // !c7 && d(c7) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(39, 59, 17), 4)));
    }
    
    //c8: it2.hasNext()
    //d(c8) = c7 <==> it1.hasNext()

    @Test
    public void testEquals_C8_false() {
        // !c8 && d(c8) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(), 4)));
    }
    
    //c9: !it1.next().equals(it2.next())
    //d(c9) = true
    

    @Test
    public void testEquals_C9_false() {
        // !c9 && d(c9) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(39, 29), 4)));
    }
    
    //c10: !it1.hasNext()
    //d(c10) = c11 <==> !it2.hasNext()
    
  
    @Test
    public void testEquals_C10_false() {
        // !c10 && d(c10) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39, 59), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(39), 4)));
    }
    
    //c11: !it2.hasNext()
    //d(c11) = c10 <==> !it1.hasNext()
    

    @Test
    public void testEquals_C11_false() {
        // !c11 && d(c11) => true
    	ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(39), 4);
        assertFalse(tree1.equals(new ArrayNTree<>(Arrays.asList(39,59), 4)));
    }
}

