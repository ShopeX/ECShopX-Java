package cn.shopex.ecshopx.goods.cron;

import cn.shopex.ecshopx.common.cron.event.CronAlertEvent;
import cn.shopex.ecshopx.goods.service.presale.GoodsPresaleEndProcessService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 预售结束自动处理 job（ECX-10820 / N1，2026-11-05 拍板：新增 1 个 job 条目）。
 *
 * <p>⚠️ 需在 xxl-job admin 手动配置调度：执行器 ecshopx-goods，JobHandler =
 * presale-end-process（建议每 5 分钟一次；本仓无种子 SQL，不自动注册）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GoodsPresaleEndProcessHandler {

	private static final String HANDLER_SHORT_NAME = "presale-end-process";

	private final GoodsPresaleEndProcessService endProcessService;
	private final ApplicationEventPublisher eventPublisher;

	@XxlJob(HANDLER_SHORT_NAME)
	public void execute() {
		long start = System.currentTimeMillis();
		try {
			int processed = endProcessService.processDuePresales();
			log.info(
					"[cron][{}] done, processed={}, costMs={}",
					HANDLER_SHORT_NAME,
					processed,
					System.currentTimeMillis() - start);
		} catch (Exception e) {
			log.error(
					"[cron][{}] failed, costMs={}",
					HANDLER_SHORT_NAME,
					System.currentTimeMillis() - start,
					e);
			eventPublisher.publishEvent(new CronAlertEvent(HANDLER_SHORT_NAME, e));
			throw e;
		}
	}
}
