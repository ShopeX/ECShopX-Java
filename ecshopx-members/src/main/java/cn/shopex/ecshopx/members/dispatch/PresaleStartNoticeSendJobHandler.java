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

package cn.shopex.ecshopx.members.dispatch;

import cn.shopex.ecshopx.common.dispatch.DispatchHandler;
import cn.shopex.ecshopx.members.service.PresaleStartNoticeWxaTemplateOrchestrator;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** 消费预售开售通知延迟任务（ECX-11314）。 */
@Component
public class PresaleStartNoticeSendJobHandler implements DispatchHandler {

	private static final Logger log = LoggerFactory.getLogger(PresaleStartNoticeSendJobHandler.class);

	private final PresaleStartNoticeWxaTemplateOrchestrator orchestrator;

	public PresaleStartNoticeSendJobHandler(PresaleStartNoticeWxaTemplateOrchestrator orchestrator) {
		this.orchestrator = orchestrator;
	}

	@Override
	public void handle(Map<String, Object> payload) {
		long companyId = extractLong(payload.get("company_id"));
		long goodsId = extractLong(payload.get("goods_id"));
		long targetEpoch = extractTargetEpoch(payload.get("target_epoch"));
		log.info(
				"[presale-start-notice] job consumed companyId={} goodsId={} targetEpoch={}",
				companyId,
				goodsId,
				targetEpoch);
		try {
			orchestrator.dispatchIfApplicable(companyId, goodsId, targetEpoch);
		} catch (RuntimeException e) {
			log.warn(
					"[presale-start-notice] send failed companyId={} goodsId={}", companyId, goodsId, e);
			throw e;
		}
	}

	private static long extractLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(raw).trim());
	}

	private static long extractTargetEpoch(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		String text = String.valueOf(raw).trim();
		if (text.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(text);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
