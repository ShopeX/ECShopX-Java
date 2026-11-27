/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.dispatch;

import cn.shopex.ecshopx.common.dispatch.DispatchHandler;
import cn.shopex.ecshopx.orders.service.presale.PresaleTailPayNoticeWxaTemplateOrchestrator;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** 消费预售尾款支付通知延迟任务（ECX-11315）。 */
@Component
public class PresaleTailPayNoticeSendJobHandler implements DispatchHandler {

	private static final Logger log = LoggerFactory.getLogger(PresaleTailPayNoticeSendJobHandler.class);

	private final PresaleTailPayNoticeWxaTemplateOrchestrator orchestrator;

	public PresaleTailPayNoticeSendJobHandler(PresaleTailPayNoticeWxaTemplateOrchestrator orchestrator) {
		this.orchestrator = orchestrator;
	}

	@Override
	public void handle(Map<String, Object> payload) {
		long companyId = extractLong(payload.get("company_id"));
		long orderId = extractLong(payload.get("order_id"));
		try {
			orchestrator.dispatchIfApplicable(companyId, orderId);
		} catch (RuntimeException e) {
			log.warn(
					"[presale-tail-pay-notice] send failed companyId={} orderId={}", companyId, orderId, e);
			throw e;
		}
	}

	private static long extractLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(raw).trim());
	}
}
