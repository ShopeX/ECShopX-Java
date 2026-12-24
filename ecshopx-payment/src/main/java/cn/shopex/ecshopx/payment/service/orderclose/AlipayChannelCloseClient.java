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

package cn.shopex.ecshopx.payment.service.orderclose;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.payment.PaymentSubjectDistributorIdPort;
import cn.shopex.ecshopx.payment.integration.alipay.AlipayNotifyOrderSidePort;
import cn.shopex.ecshopx.payment.integration.alipay.AlipayOpenapiClientFactory;
import cn.shopex.ecshopx.payment.service.AlipayOpenapiTradeQueryService;
import cn.shopex.ecshopx.payment.service.dto.AlipayTradeQueryParsedResponse;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeCloseModel;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.response.AlipayTradeCloseResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 支付宝关单（对位 {@code alipay.trade.close}）与查单回退。
 */
@Component
public class AlipayChannelCloseClient {

	private enum Probe {
		PAID,
		UNPAID,
		GONE,
		UNKNOWN
	}

	private final AlipayOpenapiClientFactory alipayOpenapiClientFactory;
	private final AlipayOpenapiTradeQueryService alipayOpenapiTradeQueryService;
	private final PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort;
	private final AlipayNotifyOrderSidePort alipayNotifyOrderSidePort;

	public AlipayChannelCloseClient(
			AlipayOpenapiClientFactory alipayOpenapiClientFactory,
			AlipayOpenapiTradeQueryService alipayOpenapiTradeQueryService,
			PaymentSubjectDistributorIdPort paymentSubjectDistributorIdPort,
			AlipayNotifyOrderSidePort alipayNotifyOrderSidePort) {
		this.alipayOpenapiClientFactory = alipayOpenapiClientFactory;
		this.alipayOpenapiTradeQueryService = alipayOpenapiTradeQueryService;
		this.paymentSubjectDistributorIdPort = paymentSubjectDistributorIdPort;
		this.alipayNotifyOrderSidePort = alipayNotifyOrderSidePort;
	}

	public CloseOutcome closeOrQuery(long companyId, String tradeId) {
		if (!StringUtils.hasText(tradeId)) {
			return CloseOutcome.STILL_UNPAID;
		}
		long distributorIdForSetting = resolveDistributorIdForSetting(companyId, tradeId);
		return closeOrQueryWithSetting(companyId, distributorIdForSetting, tradeId.trim());
	}

	private CloseOutcome closeOrQueryWithSetting(
			long companyId, long distributorIdForSetting, String tradeId) {
		final AlipayClient client;
		try {
			client = alipayOpenapiClientFactory.alipayClient(companyId, distributorIdForSetting);
		} catch (BadRequestException e) {
			return queryCloseOutcome(companyId, distributorIdForSetting, tradeId);
		}
		AlipayTradeCloseModel model = new AlipayTradeCloseModel();
		model.setOutTradeNo(tradeId);
		AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
		request.setBizModel(model);
		AlipayTradeCloseResponse closeResp;
		try {
			closeResp = client.execute(request);
		} catch (AlipayApiException e) {
			return queryCloseOutcome(companyId, distributorIdForSetting, tradeId);
		}
		if (closeResp != null && closeResp.isSuccess() && "10000".equals(trim(closeResp.getCode()))) {
			return CloseOutcome.CLOSED;
		}
		if (closeResp != null && isAlipayTradeAbsent(trim(closeResp.getSubCode()), trim(closeResp.getSubMsg()))) {
			return CloseOutcome.CLOSED;
		}
		return queryCloseOutcome(companyId, distributorIdForSetting, tradeId);
	}

	private CloseOutcome queryCloseOutcome(long companyId, long distributorIdForSetting, String tradeId) {
		return toOutcome(probeTrade(companyId, distributorIdForSetting, tradeId));
	}

	private Probe probeTrade(long companyId, long distributorIdForSetting, String tradeId) {
		try {
			AlipayTradeQueryParsedResponse parsed =
					alipayOpenapiTradeQueryService.queryTrade(companyId, distributorIdForSetting, tradeId);
			if (parsed == null) {
				return Probe.UNKNOWN;
			}
			String tradeStatus = parsed.tradeStatus() == null ? "" : parsed.tradeStatus().trim();
			if (isAlipayPaid(tradeStatus)) {
				return Probe.PAID;
			}
			if (isAlipayTradeGone(tradeStatus)) {
				return Probe.GONE;
			}
			if (StringUtils.hasText(tradeStatus)) {
				return Probe.UNPAID;
			}
			return Probe.UNKNOWN;
		} catch (BadRequestException e) {
			if (isAlipayTradeAbsent("", e == null ? "" : trim(e.getMessage()))) {
				return Probe.GONE;
			}
			return Probe.UNKNOWN;
		}
	}

	private static CloseOutcome toOutcome(Probe probe) {
		return switch (probe) {
			case PAID -> CloseOutcome.ALREADY_PAID;
			case GONE -> CloseOutcome.CLOSED;
			case UNPAID, UNKNOWN -> CloseOutcome.STILL_UNPAID;
		};
	}

	private static boolean isAlipayTradeGone(String tradeStatus) {
		return "TRADE_CLOSED".equals(tradeStatus) || "TRADE_NOT_EXIST".equals(tradeStatus);
	}

	private static boolean isAlipayTradeAbsent(String subCode, String message) {
		if ("ACQ.TRADE_NOT_EXIST".equals(subCode)) {
			return true;
		}
		return message.contains("交易不存在");
	}

	private static boolean isAlipayPaid(String tradeStatus) {
		return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
	}

	private long resolveDistributorIdForSetting(long companyId, String tradeId) {
		long raw =
				alipayNotifyOrderSidePort.resolveDistributorIdForAlipayRedis(companyId, tradeId.trim());
		return paymentSubjectDistributorIdPort.resolveActualDistributorId(companyId, raw);
	}

	private static String trim(String s) {
		return s == null ? "" : s.trim();
	}
}
