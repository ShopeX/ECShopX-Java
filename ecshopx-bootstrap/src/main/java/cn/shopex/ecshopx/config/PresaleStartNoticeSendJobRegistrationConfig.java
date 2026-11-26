package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.common.dispatch.GoodsBundleDispatchJobNames;
import cn.shopex.ecshopx.dispatch.DispatchRegistry;
import cn.shopex.ecshopx.members.dispatch.PresaleStartNoticeSendJobHandler;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

/** 注册预售开售通知发送任务消费者（ECX-11314）。 */
@Configuration
public class PresaleStartNoticeSendJobRegistrationConfig {

	private final DispatchRegistry dispatchRegistry;
	private final PresaleStartNoticeSendJobHandler presaleStartNoticeSendJobHandler;

	public PresaleStartNoticeSendJobRegistrationConfig(
			DispatchRegistry dispatchRegistry,
			PresaleStartNoticeSendJobHandler presaleStartNoticeSendJobHandler) {
		this.dispatchRegistry = dispatchRegistry;
		this.presaleStartNoticeSendJobHandler = presaleStartNoticeSendJobHandler;
	}

	@PostConstruct
	public void registerPresaleStartNoticeSendJob() {
		dispatchRegistry.registerJob(
				GoodsBundleDispatchJobNames.PRESALE_START_NOTICE_SEND, presaleStartNoticeSendJobHandler);
	}
}
