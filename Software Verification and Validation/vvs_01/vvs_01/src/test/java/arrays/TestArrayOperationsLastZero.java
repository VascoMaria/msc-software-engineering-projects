package arrays;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TestArrayOperationsLastZero {
	
	@Test
	public void testWithNullArgument() {
		int[] x = null;
		assertThrows(NullPointerException.class, () -> ArrayOperations.lastZero(x));

	}
	
	@Test
	public void testWithEmptyArray() {
		int [] x = {};
		
		assertEquals(-1, ArrayOperations.lastZero(x),"Ultimo zero");
		
	}
	
	@Test
	public void testWithArrayFilledWithZeros() {
		int [] x = {0,0,0};
		assertEquals(2,ArrayOperations.lastZero(x),"Ultimo zero");
	}
	
	@Test
	public void testWithArrayFilled() {
		int [] x = {1,0,3};
		assertEquals(1,ArrayOperations.lastZero(x),"Ultimo zero");
	}
	
	
}
