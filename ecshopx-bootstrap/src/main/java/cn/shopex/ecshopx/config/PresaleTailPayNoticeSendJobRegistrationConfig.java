package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.common.dispatch.OrdersDispatchJobNames;
import cn.shopex.ecshopx.dispatch.DispatchRegistry;
import cn.shopex.ecshopx.orders.dispatch.PresaleTailPayNoticeSendJobHandler;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

/** 注册预售尾款支付通知发送任务消费者（ECX-11315）。 */
@Configuration
public class PresaleTailPayNoticeSendJobRegistrationConfig {

	private final DispatchRegistry dispatchRegistry;
	private final PresaleTailPayNoticeSendJobHandler presaleTailPayNoticeSendJobHandler;

	public PresaleTailPayNoticeSendJobRegistrationConfig(
			DispatchRegistry dispatchRegistry,
			PresaleTailPayNoticeSendJobHandler presaleTailPayNoticeSendJobHandler) {
		this.dispatchRegistry = dispatchRegistry;
		this.presaleTailPayNoticeSendJobHandler = presaleTailPayNoticeSendJobHandler;
	}

	@PostConstruct
	public void registerPresaleTailPayNoticeSendJob() {
		dispatchRegistry.registerJob(
				OrdersDispatchJobNames.PRESALE_TAIL_PAY_NOTICE_SEND, presaleTailPayNoticeSendJobHandler);
	}
}
