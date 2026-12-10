package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.common.dispatch.GoodsBundleDispatchJobNames;
import cn.shopex.ecshopx.common.goods.PresaleStartNoticeSchedulePort;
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

/** 预售开售通知延迟任务派发（ECX-11314）：在开售前 {@value #REMIND_SECONDS_BEFORE_SALE} 秒投递。 */
@Component
public class PresaleStartNoticeDispatchPublisherImpl implements PresaleStartNoticeSchedulePort {

	/** 相对开售时刻的提前量（秒）。 */
	static final int REMIND_SECONDS_BEFORE_SALE = 10 * 60;

	private final DispatchFacade dispatchFacade;

	public PresaleStartNoticeDispatchPublisherImpl(DispatchFacade dispatchFacade) {
		this.dispatchFacade = dispatchFacade;
	}

	@Override
	public void scheduleAtSaleStart(long companyId, long goodsId, int saleStartEpoch) {
		if (companyId <= 0L || goodsId <= 0L || saleStartEpoch <= 0) {
			return;
		}
		long now = Instant.now().getEpochSecond();
		long fireAtEpoch = (long) saleStartEpoch - REMIND_SECONDS_BEFORE_SALE;
		long delaySeconds = Math.max(0L, fireAtEpoch - now);
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("company_id", companyId);
		payload.put("goods_id", goodsId);
		payload.put("target_epoch", saleStartEpoch);
		dispatchFacade.dispatchJob(
				GoodsBundleDispatchJobNames.PRESALE_START_NOTICE_SEND,
				payload,
				new DispatchOptions(
						DispatchMode.ASYNC,
						DispatchDriverType.REDIS,
						"slow",
						Duration.ofSeconds(delaySeconds),
						RetryPolicy.platformDefault()));
	}
}
