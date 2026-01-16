import java.util.Arrays;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.RecursiveTask;

public class ForkJoinCoin extends RecursiveTask<Integer> {
	private static final long serialVersionUID = 1L;
	private  static final int LIMIT = 999;
	private int coins[];
	private int index;
	private int accumulator;
	
	
	
	public ForkJoinCoin(int[] coins, int index, int accumulator) {
		this.coins = coins;
		this.index = index;
		this.accumulator = accumulator;
	}

	@Override
	protected Integer compute() {
		
		if (index >= coins.length) {
			if (accumulator < LIMIT) {
				return accumulator;
			}
			return -1;
		}
		if (accumulator + coins[index] > LIMIT) {
			return -1;
		}
		if (ForkJoinTask.getQueuedTaskCount() > 4 * Runtime.getRuntime().availableProcessors()) {
			 return Coin.seq(coins, index, accumulator);
         }
		
		if(RecursiveTask.getSurplusQueuedTaskCount() > 2) {
			return Coin.seq(coins, index, accumulator);
		}
		if(coins.length <=25 ) {
			return Coin.seq(coins, index, accumulator);
		}
		
		if(index >= 7 && index%2 != 0 ) {
			return Coin.seq(coins, index, accumulator);
		}
		
		ForkJoinCoin a = new ForkJoinCoin(coins, index+1, accumulator);
		ForkJoinCoin b = new ForkJoinCoin(coins, index+1, accumulator + coins[index]);
		a.fork();
        int bResult = b.compute();
        int aResult = a.join();

        return Math.max(aResult, bResult);
		
		
	}


}
