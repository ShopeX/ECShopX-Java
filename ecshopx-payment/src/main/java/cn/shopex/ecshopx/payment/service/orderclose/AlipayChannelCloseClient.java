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
		final AlipayClient client;
		try {
			client = alipayOpenapiClientFactory.alipayClient(companyId, distributorIdForSetting);
		} catch (BadRequestException e) {
			return CloseOutcome.STILL_UNPAID;
		}
		AlipayTradeCloseModel model = new AlipayTradeCloseModel();
		model.setOutTradeNo(tradeId.trim());
		AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
		request.setBizModel(model);
		AlipayTradeCloseResponse closeResp;
		try {
			closeResp = client.execute(request);
		} catch (AlipayApiException e) {
			return queryUnpaidOrPaidOutcome(companyId, distributorIdForSetting, tradeId);
		}
		if (closeResp != null && closeResp.isSuccess() && "10000".equals(trim(closeResp.getCode()))) {
			return CloseOutcome.CLOSED;
		}
		if (closeResp != null && "ACQ.TRADE_STATUS_ERROR".equals(trim(closeResp.getSubCode()))) {
			return queryPaidIfSuccess(companyId, distributorIdForSetting, tradeId);
		}
		return queryUnpaidOrPaidOutcome(companyId, distributorIdForSetting, tradeId);
	}

	private CloseOutcome queryPaidIfSuccess(long companyId, long distributorIdForSetting, String tradeId) {
		String tradeStatus = queryTradeStatus(companyId, distributorIdForSetting, tradeId);
		if (isAlipayPaid(tradeStatus)) {
			return CloseOutcome.ALREADY_PAID;
		}
		return CloseOutcome.STILL_UNPAID;
	}

	private CloseOutcome queryUnpaidOrPaidOutcome(long companyId, long distributorIdForSetting, String tradeId) {
		String tradeStatus = queryTradeStatus(companyId, distributorIdForSetting, tradeId);
		if (isAlipayPaid(tradeStatus)) {
			return CloseOutcome.ALREADY_PAID;
		}
		return CloseOutcome.STILL_UNPAID;
	}

	private String queryTradeStatus(long companyId, long distributorIdForSetting, String tradeId) {
		try {
			AlipayTradeQueryParsedResponse parsed =
					alipayOpenapiTradeQueryService.queryTrade(companyId, distributorIdForSetting, tradeId);
			return parsed.tradeStatus() == null ? "" : parsed.tradeStatus().trim();
		} catch (BadRequestException e) {
			return "";
		}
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