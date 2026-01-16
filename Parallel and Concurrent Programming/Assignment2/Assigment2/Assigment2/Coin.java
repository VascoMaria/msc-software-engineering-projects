import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;

public class Coin {

	public static final int LIMIT = 999;
	
	public static int[] createRandomCoinSet(int N) {
		int[] r = new int[N];
		for (int i = 0; i < N ; i++) {
			if (i % 10 == 0) {
				r[i] = 400;
			} else {
				r[i] = 4;
			}
		}
		return r;
	}

	public static void main(String[] args) throws IOException {
		
		StringBuilder sb = new StringBuilder();
		FileWriter fw = new FileWriter("ImparMaior7.csv");
		int nCores = Runtime.getRuntime().availableProcessors();
		try(BufferedWriter out = new BufferedWriter(fw)){
			
			int[] coins = createRandomCoinSet(30);
			sb.append("seconds").append("\n");
			out.write(sb.toString());
			sb.setLength(0);
			
			int repeats = 40;
			for (int i=0; i<repeats; i++) {
			long seqInitialTime = System.nanoTime();
			int rs = seq(coins, 0, 0);
			System.out.println(rs);
			long seqEndTime = System.nanoTime() - seqInitialTime;
			System.out.println(nCores + ";Sequential;" + seqEndTime);
			
				
				long parInitialTime = System.nanoTime();
				int rp = par(coins, 0, 0);
				System.out.println(rp);
				
				long parEndTime = System.nanoTime() - parInitialTime;
				double elapsedTimeInSecond = (double) parEndTime / 1_000_000_000;
				sb.append(elapsedTimeInSecond).append("\n");
				out.write(sb.toString());
				sb.setLength(0);
				
				System.out.println(nCores + ";Parallel;" + parEndTime);
				
			if (rp != rs) {
				System.out.println("Wrong Result!");
				System.exit(-1);
			}
			}
		}
		
		

	}

	static int seq(int[] coins, int index, int accumulator) {
		
		if (index >= coins.length) {
			if (accumulator < LIMIT) {
				return accumulator;
			}
			return -1;
		}
		if (accumulator + coins[index] > LIMIT) {
			return -1;
		}
		int a = seq(coins, index+1, accumulator);
		int b = seq(coins, index+1, accumulator + coins[index]);
		return Math.max(a,  b);
	}
	
	private static int par(int[] coins, int index, int accumulator) {
		int nCores = Runtime.getRuntime().availableProcessors();
		ForkJoinPool pool = new ForkJoinPool(nCores);
		return pool.invoke(new ForkJoinCoin(coins, 0, 0));
	}
	
	
	
}
