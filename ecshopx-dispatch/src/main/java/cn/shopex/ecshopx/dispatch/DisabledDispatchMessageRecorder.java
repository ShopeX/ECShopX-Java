package cn.shopex.ecshopx.dispatch;

import java.util.List;

final class DisabledDispatchMessageRecorder implements DispatchMessageRecorder {

    static final DisabledDispatchMessageRecorder INSTANCE = new DisabledDispatchMessageRecorder();

    private DisabledDispatchMessageRecorder() {
    }

    @Override
    public void record(DispatchMessage message) {
    }

    @Override
    public DispatchMessage last() {
        return null;
    }

    @Override
    public List<DispatchMessage> snapshot() {
        return List.of();
    }
}
