package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.common.dispatch.OrdersDispatchJobNames;
import cn.shopex.ecshopx.common.dispatch.PresaleTailPayNoticeSchedulePort;
import cn.shopex.ecshopx.dispatch.DispatchDriverType;
import cn.shopex.ecshopx.dispatch.DispatchFacade;
import cn.shopex.ecshopx.dispatch.DispatchMode;
import cn.shopex.ecshopx.dispatch.DispatchOptions;
import cn.shopex.ecshopx.dispatch.RetryPolicy;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** 预售尾款支付通知延迟任务派发（ECX-11315）。 */
@Component
public class PresaleTailPayNoticeDispatchPublisherImpl implements PresaleTailPayNoticeSchedulePort {

	private final DispatchFacade dispatchFacade;

	public PresaleTailPayNoticeDispatchPublisherImpl(DispatchFacade dispatchFacade) {
		this.dispatchFacade = dispatchFacade;
	}

	@Override
	public void scheduleAtTailStart(long companyId, long orderId, int tailStartEpoch) {
		if (companyId <= 0L || orderId <= 0L || tailStartEpoch <= 0) {
			return;
		}
		long now = Instant.now().getEpochSecond();
		long delaySeconds = Math.max(0L, tailStartEpoch - now);
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("company_id", companyId);
		payload.put("order_id", orderId);
		payload.put("target_epoch", tailStartEpoch);
		dispatchFacade.dispatchJob(
				OrdersDispatchJobNames.PRESALE_TAIL_PAY_NOTICE_SEND,
				payload,
				new DispatchOptions(
						DispatchMode.ASYNC,
						DispatchDriverType.REDIS,
						"slow",
						Duration.ofSeconds(delaySeconds),
						RetryPolicy.platformDefault()));
	}
}
