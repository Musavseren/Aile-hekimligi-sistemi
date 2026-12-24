package app.service;

import app.ds.CustomPriorityQueue;
import app.model.FollowUpTask;
import java.time.LocalDate;

public class ChronicCareService {
    private final CustomPriorityQueue<FollowUpTask> tasks = new CustomPriorityQueue<>();

    public void schedule(String id, String description, int priority, LocalDate due) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Hasta numarası boş olamaz.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Açıklama boş olamaz.");
        }
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Öncelik 1-5 arasında olmalı.");
        }
        if (due == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }
        tasks.add(new FollowUpTask(id, description, priority, due));
    }

    public FollowUpTask nextTask() {
        return tasks.poll();
    }

    public FollowUpTask peekTask() {
        return tasks.peek();
    }

    public boolean hasTasks() {
        return !tasks.isEmpty();
    }

    public void forEachTask(java.util.function.Consumer<FollowUpTask> visitor) {
        tasks.forEachOrdered(visitor);
    }
}
