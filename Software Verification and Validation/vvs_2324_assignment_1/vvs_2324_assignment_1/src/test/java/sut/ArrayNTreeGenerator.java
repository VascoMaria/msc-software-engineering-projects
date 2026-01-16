package sut;

import java.util.LinkedList;

import com.pholser.junit.quickcheck.generator.GenerationStatus;
import com.pholser.junit.quickcheck.generator.Generator;
import com.pholser.junit.quickcheck.random.SourceOfRandomness;

public class ArrayNTreeGenerator extends Generator<ArrayNTree<Integer>> {
	public static final int MAX_CAPACITY = 6;
	public static final int MAX_SIZE = 10;
	public static final int MAX_INT = 100;
	private int capacity;

	public ArrayNTreeGenerator(Class<ArrayNTree<Integer>> type) {
		super(type);
	}

	@Override
	public ArrayNTree<Integer> generate(SourceOfRandomness src, GenerationStatus status) {
		int size = 1 + src.nextInt(MAX_SIZE);
		capacity = 1 + src.nextInt(MAX_CAPACITY);
		LinkedList<Integer> list = new LinkedList<>();
		while (size-- > 0)
			list.add(src.nextInt(MAX_INT) + 1); // between [1,1000]
		
		ArrayNTree<Integer> tree = new ArrayNTree<>(list, capacity);
		return tree;
	}
	
}