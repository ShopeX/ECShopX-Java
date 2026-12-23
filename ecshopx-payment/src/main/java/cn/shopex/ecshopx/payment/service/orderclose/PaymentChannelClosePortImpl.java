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

import cn.shopex.ecshopx.common.port.order.OrderSuccessTradeReadPort;
import java.util.Locale;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PaymentChannelClosePortImpl implements PaymentChannelClosePort {

	private final WxpayChannelCloseClient wxpayClient;
	private final AlipayChannelCloseClient alipayClient;
	private final AdapayChannelCloseClient adapayClient;
	private final BspayChannelCloseClient bspayClient;
	private final ObjectProvider<OrderSuccessTradeReadPort> orderSuccessTradeReadPort;

	public PaymentChannelClosePortImpl(
			WxpayChannelCloseClient wxpayClient,
			AlipayChannelCloseClient alipayClient,
			AdapayChannelCloseClient adapayClient,
			BspayChannelCloseClient bspayClient,
			ObjectProvider<OrderSuccessTradeReadPort> orderSuccessTradeReadPort) {
		this.wxpayClient = wxpayClient;
		this.alipayClient = alipayClient;
		this.adapayClient = adapayClient;
		this.bspayClient = bspayClient;
		this.orderSuccessTradeReadPort = orderSuccessTradeReadPort;
	}

	@Override
	public CloseOutcome closeUnpaidTrade(long companyId, String payType, String tradeId) {
		String pt = payType == null ? "" : payType.trim().toLowerCase(Locale.ROOT);
		if (isLocalPayType(pt)) {
			return closeLocalTrade(companyId, tradeId);
		}
		if (pt.startsWith("wxpay")) {
			return wxpayClient.closeOrQuery(companyId, tradeId);
		}
		if (pt.startsWith("alipay")) {
			return alipayClient.closeOrQuery(companyId, tradeId);
		}
		if ("adapay".equals(pt)) {
			return adapayClient.closeOrQuery(companyId, tradeId);
		}
		if ("bspay".equals(pt)) {
			return bspayClient.closeOrQuery(companyId, tradeId);
		}
		return CloseOutcome.STILL_UNPAID;
	}

	private static boolean isLocalPayType(String payType) {
		return "deposit".equals(payType)
				|| "point".equals(payType)
				|| "prepaid_point".equals(payType)
				|| "pos".equals(payType);
	}

	private CloseOutcome closeLocalTrade(long companyId, String tradeId) {
		if (orderSuccessTradeReadPort == null) {
			return CloseOutcome.CLOSED;
		}
		OrderSuccessTradeReadPort port = orderSuccessTradeReadPort.getIfAvailable();
		if (port != null && StringUtils.hasText(tradeId)) {
			if (port.successTradeByTradeId(companyId, tradeId).isPresent()) {
				return CloseOutcome.ALREADY_PAID;
			}
		}
		return CloseOutcome.CLOSED;
	}
}