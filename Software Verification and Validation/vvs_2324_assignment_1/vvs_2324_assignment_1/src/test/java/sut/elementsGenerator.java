package sut;

import java.util.LinkedList;
import java.util.List;

import com.pholser.junit.quickcheck.generator.GenerationStatus;
import com.pholser.junit.quickcheck.generator.Generator;
import com.pholser.junit.quickcheck.random.SourceOfRandomness;

public class elementsGenerator extends Generator<List<Integer>> {

	public static final int MAX_SIZE = 10;
	public static final int MAX_INT = 100;

	public  elementsGenerator(Class<List<Integer>> type) {
		super(type);
	}

	@Override
	public List<Integer> generate(SourceOfRandomness src, GenerationStatus status) {
		int size = 1 + src.nextInt(MAX_SIZE);
		LinkedList<Integer> list = new LinkedList<>();
		while (size-- > 0)
			list.add(src.nextInt(MAX_INT));
		return list;
	}

}