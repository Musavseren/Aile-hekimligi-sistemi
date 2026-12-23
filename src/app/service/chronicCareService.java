package app.service;

import app.ds.CustomPriorityQueue;
import app.model.FollowUpTask;
import java.time.LocalDate;

/** Kronik hasta takip görevlerini öncelik sırasına göre tutar. Klinik karar vermez. */
public class ChronicCareService {
    private final CustomPriorityQueue<FollowUpTask> tasks = new CustomPriorityQueue<>();

    /** Yeni takip görevi ekler. Öncelik 5 en yüksek; eşitse erken tarih önce gelir. */
    public void schedule(String id, String description, int priority, LocalDate due) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Hasta numarası boş olamaz.");
        }
        if (description == null || description.isBlank()) {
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

    /** Sıradaki görevi kuyruktan çıkarır; kuyruk boşsa null döner. */
    public FollowUpTask nextTask() {
        return tasks.poll();
    }

    /** Sıradaki görevi çıkarmadan gösterir; kuyruk boşsa null döner. */
    public FollowUpTask peekTask() {
        return tasks.peek();
    }

    public boolean hasTasks() {
        return !tasks.isEmpty();
    }
}
