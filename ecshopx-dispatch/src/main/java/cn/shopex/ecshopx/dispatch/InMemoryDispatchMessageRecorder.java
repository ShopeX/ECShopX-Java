package cn.shopex.ecshopx.dispatch;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class InMemoryDispatchMessageRecorder implements DispatchMessageRecorder {

    private final int capacity;
    private final Deque<DispatchMessage> messages = new ArrayDeque<>();

    public InMemoryDispatchMessageRecorder(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    @Override
    public synchronized void record(DispatchMessage message) {
        if (messages.size() == capacity) {
            messages.removeFirst();
        }
        messages.addLast(message);
    }

    @Override
    public synchronized DispatchMessage last() {
        return messages.peekLast();
    }

    @Override
    public synchronized List<DispatchMessage> snapshot() {
        return List.copyOf(new ArrayList<>(messages));
    }
}
