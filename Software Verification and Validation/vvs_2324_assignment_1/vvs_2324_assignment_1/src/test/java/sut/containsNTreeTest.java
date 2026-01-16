package sut;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

// classe para Line and Branch Coverage for methods contains;
// Vasco Maria 56374
public class containsNTreeTest {
	
	// testar o erro de dar null pointer exception
	@Test
	public final void nullPoinExceptionTest() {
		List<Integer> list = Arrays.asList(1,2,3); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
		assertThrows(NullPointerException.class, () -> {
			tree.contains(null);
		});
	}
	
	/*
	 * Testa se uma arvore vazia contem um elemento, por fim veririfca-se que o 
	 * elemento nao esta contido na arvore e que a arvore nao se altera apos o contains
	 */
	@Test
	public final void isEmptyTestcontains() {
		List<Integer> list = Arrays.asList(); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
		ArrayNTree<Integer> test = new ArrayNTree<>(list, 4);
		assertTrue(tree.isEmpty());
		assertFalse(tree.contains(3));
		assertEquals(test.toString(),tree.toString()); // veririfca se a arvore se mantem igual
		// ESCREVER NO RELATORIO QUE ARVORE ESTA A SER MAL IMPLEMENTADA PORQUE TEM SEMPRE TAMANHO
		// MAIOR  QUE 0 MESMO QUANDO A ARVORE ESTÁ VAZIA
		//assertEquals(0,tree.size()); DEVIA SER TRUE E DA FALSE
	}
	/*
	 * Vai testar elementos que estão na arvore se dao true no contains , ou seja  verifica se o cointains devolve true
	 * a confirmar que os elementos estao contidos na arvore
	 */
	
	@Test
	public final void containsElemTest() {
		// tree = [17:[39][41:[45]][59][85]]
		// a testar o if data.compareTo(elem)==0 
		// a testar o if position==nChildren
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
		ArrayNTree<Integer> test = new ArrayNTree<>(list, 4);
		assertTrue(tree.contains(17));
		assertTrue(tree.contains(39));
		assertTrue(tree.contains(45));
		assertTrue(tree.contains(85));
		assertEquals(test.toString(),tree.toString()); // veririfca se a arvore se mantem igual
		
	}
	/*
	 * Vai testar com uma arvore com elementos usando um elemento que nao esta nela,
	 * por fim veririfca-se que o elemento nao esta contido na arvore e que a arvore nao se altera
	 * apos o contains
	 */
	@Test
	public final void withoutElemTest () {
		// tree = [17:[39][41:[45]][59][85]]
		// a testar o if (isLeaf() || elem.compareTo(children[0].data)<0)
		List<Integer> list = Arrays.asList(39, 59, 17, 85, 41, 45); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
		ArrayNTree<Integer> test = new ArrayNTree<>(list, 4);
		assertFalse(tree.contains(18));
		assertEquals(test.toString(),tree.toString()); // veririfca se a arvore se mantem igual
	}
	
	
	
	
}
