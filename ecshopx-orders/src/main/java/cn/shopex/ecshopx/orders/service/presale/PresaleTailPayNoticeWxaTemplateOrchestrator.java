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

package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.common.port.orders.PresaleTailPayNoticeWxaSubscribeSendPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 预售尾款支付通知发送（ECX-11315，模板库 16435）。 */
@Service
public class PresaleTailPayNoticeWxaTemplateOrchestrator {

	private static final Logger log =
			LoggerFactory.getLogger(PresaleTailPayNoticeWxaTemplateOrchestrator.class);

	static final String SCENE = "presaleTailPayNotice";
	/** 任务备注原文：您预定的商品开始付尾款啦，支付后会尽快发货～ */
	static final String NOTICE_TEXT = "您预定的商品开始付尾款啦，支付后会尽快发货～";
	private static final ZoneId TAIL_TIME_ZONE = ZoneId.of("Asia/Shanghai");
	private static final DateTimeFormatter TAIL_TIME_FORMAT =
			DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm").withZone(TAIL_TIME_ZONE);

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final TradeMapper tradeMapper;
	private final OrderPresalePaymentStateService paymentStateService;
	private final PresaleTailPayNoticeWxaSubscribeSendPort sendPort;

	public PresaleTailPayNoticeWxaTemplateOrchestrator(
			NormalOrdersMapper normalOrdersMapper,
			OrderPresalePaymentNodeMapper nodeMapper,
			TradeMapper tradeMapper,
			OrderPresalePaymentStateService paymentStateService,
			PresaleTailPayNoticeWxaSubscribeSendPort sendPort) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.nodeMapper = nodeMapper;
		this.tradeMapper = tradeMapper;
		this.paymentStateService = paymentStateService;
		this.sendPort = sendPort;
	}

	public void dispatchIfApplicable(long companyId, long orderId) {
		try {
			if (companyId <= 0L || orderId <= 0L) {
				return;
			}
			NormalOrders order =
					normalOrdersMapper.selectOne(
							new LambdaQueryWrapper<NormalOrders>()
									.eq(NormalOrders::getCompanyId, companyId)
									.eq(NormalOrders::getOrderId, orderId)
									.last("LIMIT 1"));
			if (order == null || !Boolean.TRUE.equals(order.getIsPresale())) {
				return;
			}
			String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
			if (!"ADVANCE_PAY".equals(payStatus) && !"TAIL_PAY".equals(payStatus)) {
				return;
			}
			OrderPresalePaymentNode tail =
					nodeMapper.selectOne(
							new LambdaQueryWrapper<OrderPresalePaymentNode>()
									.eq(OrderPresalePaymentNode::getCompanyId, companyId)
									.eq(OrderPresalePaymentNode::getOrderId, orderId)
									.eq(OrderPresalePaymentNode::getNodeType, "tail")
									.last("LIMIT 1"));
			if (tail == null || "PAYED".equals(tail.getPayStatus())) {
				return;
			}
			if (paymentStateService.cashPayable(tail) <= 0) {
				return;
			}

			Trade trade = latestSuccessTrade(companyId, orderId);
			String openid = trade == null ? "" : trim(trade.getOpenId());
			String appid = trade == null ? "" : trim(trade.getWxaAppid());
			if (!StringUtils.hasText(openid) || !StringUtils.hasText(appid)) {
				return;
			}

			if ("ADVANCE_PAY".equals(payStatus)) {
				paymentStateService.enterTailWindow(companyId, orderId);
			}

			String displayName = truncateByCodePoints(trim(order.getTitle()), 20);
			String snapshot = order.getPresaleSnapshot();
			Integer tailStart = OrderPresaleSnapshotSupport.tailStartEpoch(snapshot);
			Integer tailEnd = OrderPresaleSnapshotSupport.tailEndEpoch(snapshot);
			if (tailEnd == null && order.getTailPayDeadline() != null) {
				tailEnd = order.getTailPayDeadline();
			}
			Map<String, Object> dataFields = new LinkedHashMap<>();
			dataFields.put("order_id", String.valueOf(orderId));
			dataFields.put("item_name", displayName);
			dataFields.put("tail_start_time", formatTailTime(tailStart));
			dataFields.put("tail_end_time", formatTailTime(tailEnd));
			dataFields.put("notice", NOTICE_TEXT);

			Map<String, Object> send = new LinkedHashMap<>();
			send.put("scenes_name", SCENE);
			send.put("company_id", companyId);
			send.put("appid", appid);
			send.put("openid", openid);
			send.put("data", dataFields);
			send.put("page_query_str", "order_id=" + orderId);
			sendPort.send(send, true);
		} catch (RuntimeException e) {
			log.debug("presaleTailPayNotice wxa send skipped: {}", e.toString());
		}
	}

	private Trade latestSuccessTrade(long companyId, long orderId) {
		return tradeMapper.selectOne(
				new LambdaQueryWrapper<Trade>()
						.eq(Trade::getCompanyId, String.valueOf(companyId))
						.eq(Trade::getOrderId, String.valueOf(orderId))
						.eq(Trade::getTradeState, "SUCCESS")
						.orderByDesc(Trade::getTimeStart)
						.last("LIMIT 1"));
	}

	static String formatTailTime(Integer epochSeconds) {
		if (epochSeconds == null || epochSeconds <= 0) {
			return "";
		}
		return TAIL_TIME_FORMAT.format(Instant.ofEpochSecond(epochSeconds.longValue()));
	}

	private static String trim(String s) {
		return s == null ? "" : s.trim();
	}

	private static String truncateByCodePoints(String s, int maxCodePoints) {
		if (s == null || s.isEmpty() || maxCodePoints <= 0) {
			return s == null ? "" : s;
		}
		int count = 0;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < s.length(); ) {
			int cp = s.codePointAt(i);
			if (count >= maxCodePoints) {
				break;
			}
			sb.appendCodePoint(cp);
			count++;
			i += Character.charCount(cp);
		}
		return sb.toString();
	}
}
