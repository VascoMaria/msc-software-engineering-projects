package sut;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

// classe para Line and Branch Coverage for methods equals;
// Vasco Maria 56374
public class equalsTest {
	
	/*
	 * Teste para ir para comparar o one == other no equals
	 */
	@Test
	public final void thisOtherSameObjectTest() {
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 2);
		assertEquals(true, tree.equals(tree), "compara o one == other");
		
	}
	
	/*
	 * Teste para comparar arvores com elementos iguais mas com diferentes capacidades 
	 * e veririfcar que sao iguais
	 */
	@Test
	public final void equalsTreesWithDifferentsCapacityTest() {
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 2);
		ArrayNTree<Integer> tree2 = new ArrayNTree<>(list, 4);
		assertTrue( tree.equals(tree2));
	}
	
	/*
	 * Teste para comparar arvores iguais , usando duas arvores , onde acaba-se por inserir 
	 * na segunda arvore o 45 para ser igual a primeira , e por fim verifica-se se 
	 * são iguais
	 * Vai testar tambem o caminho do if !it1.hasNext() && !it2.hasNext()
	 */
	@Test 
	public final void equalsTreesTest() {
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		List<Integer> list2 = Arrays.asList(39, 59, 17, 85, 41); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 2);
		ArrayNTree<Integer> tree2 = new ArrayNTree<>(list2, 2);
		tree2.insert(45);
		assertTrue(tree.equals(tree2),"vai testar no final o if !it1.hasNext() && !it2.hasNext()");
	}
	
	/*
	 * teste para comparar duas arvores quase iguais excepto o ultimo elemento , usando assim o 
	 * while de it1.hasNext() && it2.hasNext() e tamabem o if !it1.next().equals(it2.next()),
	 * por fim verifica-se que nao sao iguais 
	 */
	@Test
	public final void diferentsTreesTest() {
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		List<Integer> list2 = Arrays.asList(39, 59, 17, 85, 41,46); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 2);
		ArrayNTree<Integer> tree2 = new ArrayNTree<>(list2, 2);
		assertFalse( tree.equals(tree2),"vai testar o while de it1.hasNext() && it2.hasNext()e o if dentro"
				+ "!it1.next().equals(it2.next()");
	}
	
	/*
	 * Teste de arvores com elementos de diferentes tipos que vai veririfcar que nao sao iguais
	 */
	@Test
	public final void diferentsObjectsTest(){
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		List<String> listS = Arrays.asList("s","d","v","r","j");
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 2);
		ArrayNTree<String> treeS = new ArrayNTree<>(listS, 2);
		assertEquals(false,tree.equals(treeS));
	}
	
	/*
	 * Teste para verificar o caso do null pointer eception
	 */
	@Test 
	public final void emptyTree() {
		List<Integer> list = Arrays.asList(); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
		ArrayNTree<Integer> tree2 = new ArrayNTree<>(list, 4);
		assertThrows(NullPointerException.class, () -> {
			tree.equals(tree2);
		});
	}
	
	/*
	 * Teste para verificar o equals na mesma arvore
	 */
	@Test
	public final void testEqualsSameInstance() {
        ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 2);
        assertTrue(tree1.equals(tree1));
    }
	
	/*
	 * Teste para comparar uma tree com um objeto null
	 */
    @Test
    public final void testEqualsNull() {
        ArrayNTree<Integer> tree = new ArrayNTree<>(Arrays.asList(1, 2, 3), 2);
        assertFalse(tree.equals(null));
        
    }

    /*
     * Teste para comparar uma tree a um objeto (string) sem ser uma arvore
     */
    @Test
    public final void testEqualsDifferentClasses() {
        ArrayNTree<Integer> tree = new ArrayNTree<>(Arrays.asList(1, 2, 3), 2);
        assertFalse(tree.equals("string"));
    }

    /*
     * Teste para comparar arvores de tamanhos diferentes e por fim verificar que nao 
     * sao iguais
     */
    @Test
    public final void testEqualsDifferentSize() {
        ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 2);
        ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(1, 2), 2);
        assertFalse(tree1.equals(tree2));
        assertFalse(tree2.equals(tree1));
    }

    /*
     * Teste para comparar duas arvores que tem os elementos , mas foram colocados de ordem diferente
     * que por fim verifica se as arvores sao iguais
     */
    @Test
    public final void testEqualsSameElementsDifferentStructure() {
        ArrayNTree<Integer> tree1 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 2);
        ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(2, 3, 1), 2);
        assertTrue(tree1.equals(tree2));
        assertEquals(tree1.toString(),tree2.toString());
    }
 
    // Bug que encontrei que nao da para testar quando a primeira que invoca o metodo equals é null
    
//    @Test
//    public final void testEqualsBothNull() {
//        ArrayNTree<Integer> tree1 = null;
//        ArrayNTree<Integer> tree2 = null;
//   	  ArrayNTree<Integer> tree1Error = new ArrayNTree<>(Arrays.asList(), 2);
//	      ArrayNTree<Integer> tree2Error = new ArrayNTree<>(Arrays.asList(), 2);
//        assertTrue(tree1.equals(tree2));
//		  assertTrue(tree1Error.equals(tree2Error));
//    }
//
//    @Test
//    public final void testEqualsFirstNull() {
//        ArrayNTree<Integer> tree1 = null;
//        ArrayNTree<Integer> tree2 = new ArrayNTree<>(Arrays.asList(1, 2, 3), 2);
//        assertFalse(tree1.equals(tree2));
//    }


	
}
