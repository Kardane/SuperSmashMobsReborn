package org.karn.supersmashmobs.game;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntPredicate;

public class TickTaskScheduler {
	public static final TickTaskScheduler INSTANCE = new TickTaskScheduler();

	private final PriorityQueue<ScheduledTask> taskQueue = new PriorityQueue<>();
	private int currentTick = 0;

	private TickTaskScheduler() {
		ServerTickEvents.END_SERVER_TICK.register(this::onTick);
	}

	public void schedule(@NotNull Consumer<MinecraftServer> task, int delay) {
		taskQueue.add(new ScheduledTask(currentTick + delay, task, false, 0, null));
	}

	public TaskHandle scheduleRepeat(@NotNull Consumer<MinecraftServer> task, int delay, int interval) {
		return scheduleRepeat(task, null, delay, interval);
	}

	public TaskHandle scheduleRepeat(@NotNull Consumer<MinecraftServer> task, @Nullable IntPredicate condition,
			int delay, int interval) {
		ScheduledTask scheduledTask = new ScheduledTask(currentTick + delay, task, true, interval, condition);
		taskQueue.add(scheduledTask);
		return new TaskHandle(scheduledTask);
	}

	private void onTick(MinecraftServer server) {
		currentTick = server.getTicks();

		while (!taskQueue.isEmpty() && taskQueue.peek().executionTick <= currentTick) {
			ScheduledTask task = taskQueue.poll();

			if (task.isCancelled.get()) {
				continue;
			}

			try {
				if (task.shouldRun(currentTick)) {
					task.action.accept(server);
				} else if (task.isRepeat) {
					// Condition failed for repeating task, cancel it
					task.isCancelled.set(true);
					continue;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}

			if (task.isRepeat && !task.isCancelled.get()) {
				task.executionTick = currentTick + task.interval;
				taskQueue.add(task);
			}
		}
	}

	private static class ScheduledTask implements Comparable<ScheduledTask> {
		long executionTick;
		final Consumer<MinecraftServer> action;
		final boolean isRepeat;
		final int interval;
		final IntPredicate condition;
		final AtomicBoolean isCancelled = new AtomicBoolean(false);

		public ScheduledTask(long executionTick, Consumer<MinecraftServer> action, boolean isRepeat, int interval,
				IntPredicate condition) {
			this.executionTick = executionTick;
			this.action = action;
			this.isRepeat = isRepeat;
			this.interval = interval;
			this.condition = condition;
		}

		public boolean shouldRun(int currentTick) {
			if (condition == null)
				return true;
			return condition.test(currentTick);
		}

		@Override
		public int compareTo(@NotNull ScheduledTask o) {
			return Long.compare(this.executionTick, o.executionTick);
		}
	}

	public static class TaskHandle {
		private final ScheduledTask task;

		public TaskHandle(ScheduledTask task) {
			this.task = task;
		}

		public void cancel() {
			task.isCancelled.set(true);
		}
	}
}
