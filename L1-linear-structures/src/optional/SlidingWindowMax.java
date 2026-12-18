package optional;

import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowMax {

    public static int[] maxSlidingWindow(int[] nums, int k) {
        int[] result = new int[nums.length - k + 1];
        Deque<Integer> deque = new ArrayDeque<>();  // stores indices

        for (int i = 0; i < nums.length; i++) {
            // remove from back while nums[back] <= nums[i]
            while (!deque.isEmpty() && nums[deque.peekLast()] <= nums[i]) {
                deque.removeLast();
            }
            // add i to the back
            deque.addLast(i);
            // remove from front if it's fallen out of the window
            if (!deque.isEmpty() && deque.peekFirst() <= i - k) {
                deque.removeFirst();
            }
            // if the window is full (i >= k - 1), record the max
            if (i >= k - 1) {
                result[i - k + 1] = nums[deque.peekFirst()];
            }
        }

        return result;
    }

    public static void main(String[] args) {
        int[] result1 = maxSlidingWindow(new int[]{2, 7, 3, 1, 5, 2, 6, 2}, 4);
        System.out.println("k=4: " + java.util.Arrays.toString(result1) + " (expected [7, 7, 5, 6, 6])");

        int[] result2 = maxSlidingWindow(new int[]{2, 7, 3, 1, 5, 2, 6, 2}, 1);
        System.out.println("k=1: " + java.util.Arrays.toString(result2) + " (expected [2, 7, 3, 1, 5, 2, 6, 2])");

        int[] result3 = maxSlidingWindow(new int[]{2, 7, 3, 1, 5, 2, 6, 2}, 8);
        System.out.println("k=8: " + java.util.Arrays.toString(result3) + " (expected [7])");
    }
}
