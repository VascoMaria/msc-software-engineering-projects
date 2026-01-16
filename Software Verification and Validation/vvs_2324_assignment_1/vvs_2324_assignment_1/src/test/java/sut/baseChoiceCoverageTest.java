package sut;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;

public class baseChoiceCoverageTest {
	
	
	
//	For methods equals and equalTrees, include a test set based of Input State
//	Partitioning, namely Base Choice Coverage, using the following characteristics:
//	1. Tree 1 is empty
//	2. Tree 2 is empty
//	3. Tree 2 is null
//	4. Tree 1 intersection of Tree 2 is empty/full/partial

    
	@Test
	public void testEmptyTree1() {
        ArrayNTree<Integer> tree1Empty = new ArrayNTree<>(3);
        ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 3);
        assertFalse(tree2.equals(tree1Empty));
    }
	@Test
	public void testEmptyTree2() {
        ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 3);
        ArrayNTree<Integer> tree2Empty = new ArrayNTree<>(3);
        assertFalse(tree1.equals(tree2Empty));
    }
	@Test
	public void testNullTree2() {
        ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 3);
        ArrayNTree<Integer> tree2 = null;
        assertFalse(tree1.equals(tree2));
        assertEquals(null,tree2);
    }
	@Test
	public void testEmptyIntersection() {
        ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 3);
        ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(4, 5, 6), 3);
        assertFalse(tree1.equals(tree2));
    }
	@Test
	public void testFullIntersection() {
        ArrayNTree<Integer> tree1Full = new ArrayNTree<>(Arrays.asList(1, 2, 3), 3);
        ArrayNTree<Integer> tree2Full = new ArrayNTree<>(Arrays.asList(1, 2, 3), 3);
        assertTrue(tree1Full.equals(tree2Full));
    }
	
	@Test
	public void testPartialIntersection() {
        ArrayNTree<Integer> tree1Partial = new ArrayNTree<>(Arrays.asList(1, 2, 4), 3);
        ArrayNTree<Integer> tree2Partial = new ArrayNTree<>(Arrays.asList(4, 5, 6), 3);
        assertFalse(tree1Partial.equals(tree2Partial));
    }
	
}

