package sut;
import org.junit.runner.RunWith;

import com.pholser.junit.quickcheck.From;
import com.pholser.junit.quickcheck.Property;
import com.pholser.junit.quickcheck.runner.JUnitQuickcheck;
import java.util.List;
import java.util.Collections;
import static org.junit.Assert.assertTrue;

//Vasco Maria 56374

@RunWith(JUnitQuickcheck.class)
public class nTreeQuickCheck {

	/*
	 * Given a set of elements, shuffling their order of insertion does not break
	 * the n-tree’s invariant
	 * 
	 * É gerado uma lista de inteiros random e é criada uma tree com essa lista, depois essa lista é misturada
	 * e adiocionada e é criada uma tree2 com essa lista misturada, por fim compara-se as duas para saber se são iguais
	 * */
	@Property
	public void shufflingDoesNotBreakInvariant(@From(elementsGenerator.class) List<Integer> lista) {
		ArrayNTree<Integer> tree = new ArrayNTree<>(lista,5);
		Collections.shuffle(lista);
		ArrayNTree<Integer> tree2 = new ArrayNTree<>(lista,5);
		assertTrue(tree.equals(tree2));
	}
	
	/*
	 * If you remove all elements from a tree, the n-tree must be empty
	 * 
	 * É gerado uma tree random e todos os elementos desta são removidos, no fim verifica-se se está vazia
	 */
	
	@Property
	public void removeAllElements(@From(ArrayNTreeGenerator.class) ArrayNTree<Integer> tree) {
		List<Integer> listElements = tree.toList();
		listElements.forEach((i) -> tree.delete(i));
		assertTrue(tree.isEmpty());
	}
	
	/*
	 * Given a n-tree, inserting and then removing the same element will not
	 * modify other elements
	 * É gerado uma tree random e um numero random entre 1 e 18 , depois é inserido e removido na tree
	 * que logo de a seguir é verificado que a tree permanece igual
	 * 
	 * */
	@Property 
	public void testInsertAndRemoveSameElement(@From(ArrayNTreeGenerator.class) ArrayNTree<Integer> tree) {
		ArrayNTree<Integer> test = tree;
		Integer elemento = (int) (Math.floor(Math.random() * (18 - 1)) + 1);
		tree.insert(elemento);
		tree.delete(elemento);
		assertTrue(tree.equals(test));
	}
	
	/*
	 * Given a n-tree, inserting all its elements again will produce no effect
	 * 
	 * Gera-se uma tree , que vai buscar os seus elementos e tentar inseri-los sendo que 
	 * no fim é verifica-se que a tree se mantém igual
	 *  
	 * */
	@Property 
	public void testInsertAllSameElements(@From(ArrayNTreeGenerator.class) ArrayNTree<Integer> tree) {
		ArrayNTree<Integer> test = tree;
		List<Integer> listElements = tree.toList();
		listElements.forEach((i) -> tree.insert(i));
		assertTrue(tree.equals(test));
	}
	
	/*
	 * Given a n-tree, inserting an element already there several times over will
	 * produce no effect
	 * Gera uma tree, e vai buscar um elemento da tree aleatorio, depois é inserido um número de vezes
	 * aleatorio na tree,por fim é verifica-se que a tree se mantém igual
	 * 
	 * */
	@Property 
	public void testInsertSameElement(@From(ArrayNTreeGenerator.class) ArrayNTree<Integer> tree) {
		ArrayNTree<Integer> test = tree;
		List<Integer> elementos = tree.toList();
		Integer child = elementos.get((int) (Math.floor(Math.random()*elementos.size())));
		int timesToInsert = (int) (Math.floor(Math.random() * (18 - 1)) + 1);
		for (int i = 0; i < timesToInsert; i++) {
			tree.insert(child);
		}
		
		assertTrue(tree.equals(test));
	}
}
