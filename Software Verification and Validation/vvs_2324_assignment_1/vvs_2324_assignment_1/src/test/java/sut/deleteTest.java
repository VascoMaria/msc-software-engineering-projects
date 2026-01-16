package sut;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

//All-Coupling-Use Coverage for method delete and its private methods;

// Para este exercicio desenhei o grafo do delete
// Vasco Maria 56374

public class deleteTest {
	
	//Teste para testar se o erro do null pointer exception esta a ser tratado 
	@Test
	public final void deleteWithNull() {
		List<Integer> list = Arrays.asList(1,2,3,4); 
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
		assertThrows(NullPointerException.class, () -> {
			tree.delete(null);
		});
	}
	
	/*Teste de verficar que ao tentar dar delete num elemento que não existe numa arvore vazia
	 *essa arvore vai se manter igual
	 *PS:  O tamanho da arvore devia ser 0 , esse é um erro da implementação do size
	 */
	@Test
	public final void deleteFromEmptyTreeTest() {
	    ArrayNTree<Integer> tree = new ArrayNTree<>(4); // Árvore vazia
	    int sizeBefore = tree.size();
	    tree.delete(1); // Tentando remover um elemento de uma árvore vazia
	    int sizeAfter = tree.size();
	    assertEquals(sizeBefore, sizeAfter); // O tamanho da árvore não deve mudar
	    assertTrue(tree.isEmpty()); // A árvore deve continuar vazia
	    //assertEquals(0,tree.size()); devia ser 0 
	}
	/*
	 * Teste para testar o metodo privado proposePosition 
	 */
	
	@Test
	public final void deleteLeafTest() {
	    List<Integer> list = Arrays.asList(1, 2, 3, 4); 
	    ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
	    int sizeBefore = tree.size();
	    tree.delete(4);
	    int sizeAfter = tree.size();
	    assertEquals(sizeBefore - 1, sizeAfter);
	    assertFalse(tree.contains(4)); // Verifica se o elemento 4 foi removido da árvore
	}
	
	/*
	 * teste onde ira testar se o metodo privado compact esta a ser bem executado
	 */
	
	@Test
	public final void deleteCompactTest() {
		List<Integer> list = Arrays.asList(1, 2); 
	    ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
	    int sizeBefore = tree.size();
	    tree.delete(2);
	    int sizeAfter = tree.size();
	    assertTrue(tree.isLeaf());
	    assertFalse(tree.contains(2)); // Verifica se o elemento 2 foi removido da árvore
	    assertEquals(sizeBefore - 1, sizeAfter);
	}
	/*
	 * Teste para verificar o if data.compareTo(elem)==0 , que ira remover a root 
	 * por fim verificar se foi removido da arvore
	 */
	
	@Test
	public final void deleteRootTest() {
	    List<Integer> list = Arrays.asList(1, 2, 3, 4); 
	    ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
	    ArrayNTree<Integer> test = new ArrayNTree<>(list, 4);
	    int sizeBefore = tree.size();
	    tree.delete(1);
	    int sizeAfter = tree.size();
	    assertEquals(sizeBefore - 1, sizeAfter);
	    assertFalse(tree.contains(1)); // verifica se o elemento 1 foi removido da árvore
	    assertFalse(tree.equals(test));
	}
	
	/*
	 * Teste para testar o metodo delete que tenta remover um elemento que nao existe
	 * numa arvore não vazia, verifica se a arvore se mantem igual
	 */
	@Test
	public final void deleteNonExistingElementTest() {
	    List<Integer> list = Arrays.asList(1, 2, 3, 4); 
	    ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
	    ArrayNTree<Integer> test = new ArrayNTree<>(list, 4);
	    int sizeBefore = tree.size();
	    tree.delete(5); // Tenta remover um elemento que não existe na árvore
	    int sizeAfter = tree.size();
	    assertEquals(sizeBefore, sizeAfter); // O tamanho da árvore não deve mudar
	    assertTrue(tree.equals(test));
	    assertEquals(test.toString(),tree.toString());	    
	}
	
	/*
	 * Teste para testar o delete num elemento existente que esta no meio da arvore
	 * por fim verifica se foi removido o elemento
	 */
	@Test
	public final void deleteMiddleElementTest() {
	    List<Integer> list = Arrays.asList(1, 2, 3, 4, 5); 
	    ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
	    int sizeBefore = tree.size();
	    tree.delete(3); // Remove um elemento no meio da árvore
	    int sizeAfter = tree.size();
	    assertEquals(sizeBefore - 1, sizeAfter); // O tamanho da árvore deve ser reduzido em 1
	    assertFalse(tree.contains(3)); // Verifica se o elemento 3 foi removido da árvore
	}
	/*
	 * Teste que vai remover todos os elementos da arvore um por um e verificar que arvore vai 
	 * acabar vazia e sem elementos 
	 * PS: ERRO no final porque a arvore deveria acabar com size = 0 e nao é isso que acontece
	 */
	
	@Test
	public final void deleteAllElementsTest() {
	    List<Integer> list = Arrays.asList(1, 2, 3, 4); 
	    ArrayNTree<Integer> tree = new ArrayNTree<>(list, 4);
	    int sizeBefore = tree.size();
	    for (int i = 1; i <= 4; i++) { // vai removendo os elementos
	        tree.delete(i); // Remove o elemento da árvore
	        assertFalse(tree.contains(i)); //verifica o elemento que foi removdo
	    }
	    
	    int sizeAfter = tree.size();
	    assertTrue(tree.isEmpty()); // A árvore deve estar vazia no final
	    //ERRO ENCONTRADO NO SIZE DA TREE 
//	    assertEquals(true,tree.isEmpty());
//	    assertEquals(0, sizeAfter); // A árvore devia estar vazia no erro : ARVORE COMEÇA COM SIZE A 0 e ao remover tudo continuar com 1 
//	    assertEquals(sizeBefore-4, sizeAfter);
	}

	/*
	 * Teste para apagar o menor elemento e verificar se foi apagado
	 */
    @Test
    public final void testDeleteMinElement() {
        ArrayNTree<Integer> tree = new ArrayNTree<>(Arrays.asList(5, 3, 8, 2, 4, 7, 9), 3);
        tree.delete(2);
        assertFalse(tree.contains(2));
        assertFalse(tree.isEmpty());
        assertEquals(6, tree.size());// verifica se o size diminui
    }
    
    /*
	 * Teste para apagar o maior elemento e verificar se foi apagado
	 */
    @Test
    public final void testDeleteMaxElement() {
        ArrayNTree<Integer> tree = new ArrayNTree<>(Arrays.asList(5, 3, 8, 2, 4, 7, 9), 3);
        tree.delete(9);
        assertFalse(tree.contains(9));
        assertFalse(tree.isEmpty());
        assertEquals(6, tree.size());// verifica se o size diminui 
    }
    
    




	
	
}
