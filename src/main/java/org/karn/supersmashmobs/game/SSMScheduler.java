package org.karn.supersmashmobs.game;

import net.minecraft.server.MinecraftServer;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;

public final class SSMScheduler {
	public static final SSMScheduler INSTANCE = new SSMScheduler();

	private SSMScheduler() {
		// No registration needed, TickTaskScheduler handles the loop
	}

	/**
	 * queue a one-shot task to be executed on the server thread at the end of the
	 * current tick and capture the result
	 * in a {@link CompletableFuture}
	 *
	 * @param task the action to perform
	 */
	public <T> CompletableFuture<T> submit(Function<MinecraftServer, T> task) {
		return this.submit(task, 0);
	}

	/**
	 * queue a one time task to be executed on the server thread and capture the
	 * result in a {@link CompletableFuture}
	 *
	 * @param delay how many ticks in the future this should be called, where 0
	 *              means at the end of the current tick
	 * @param task  the action to perform
	 */
	public <T> CompletableFuture<T> submit(Function<MinecraftServer, T> task, int delay) {
		var future = new CompletableFuture<T>();
		TickTaskScheduler.INSTANCE.schedule(server -> {
			var result = task.apply(server);
			future.complete(result);
		}, delay);
		return future;
	}

	/**
	 * queue a one-shot task to be executed on the server thread at the end of the
	 * current tick
	 *
	 * @param task the action to perform
	 */
	public void submit(Consumer<MinecraftServer> task) {
		this.submit(task, 0);
	}

	/**
	 * queue a one time task to be executed on the server thread
	 *
	 * @param delay how many ticks in the future this should be called, where 0
	 *              means at the end of the current tick
	 * @param task  the action to perform
	 */
	public void submit(Consumer<MinecraftServer> task, int delay) {
		TickTaskScheduler.INSTANCE.schedule(task, delay);
	}

	/**
	 * schedule a repeating task that is executed infinitely every n ticks
	 *
	 * @param task     the action to perform
	 * @param delay    how many ticks in the future this event should first be
	 *                 called
	 * @param interval the number of ticks in between each execution
	 */
	public void repeat(Consumer<MinecraftServer> task, int delay, int interval) {
		this.repeatWhile(task, null, delay, interval);
	}

	/**
	 * repeat the given task until the predicate returns false
	 *
	 * @param task      the action to perform
	 * @param condition whether or not to reschedule the task again, with the
	 *                  parameter being the current tick
	 * @param delay     how many ticks in the future this event should first be
	 *                  called
	 * @param interval  the number of ticks in between each execution
	 */
	public void repeatWhile(Consumer<MinecraftServer> task, IntPredicate condition, int delay, int interval) {
		TickTaskScheduler.INSTANCE.scheduleRepeat(task, condition, delay, interval);
	}
}
