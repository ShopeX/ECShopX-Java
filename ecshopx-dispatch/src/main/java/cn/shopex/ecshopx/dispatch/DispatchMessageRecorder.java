package cn.shopex.ecshopx.dispatch;

import java.util.List;

public interface DispatchMessageRecorder {

    void record(DispatchMessage message);

    DispatchMessage last();

    List<DispatchMessage> snapshot();

    static DispatchMessageRecorder disabled() {
        return DisabledDispatchMessageRecorder.INSTANCE;
    }
}
