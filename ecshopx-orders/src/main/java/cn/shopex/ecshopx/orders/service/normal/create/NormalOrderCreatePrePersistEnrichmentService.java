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

package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import cn.shopex.ecshopx.orders.service.normal.NormalOrderMemberGetPointsService;
import cn.shopex.ecshopx.orders.service.normal.OrderAutoCancelTimeSupport;
import cn.shopex.ecshopx.orders.service.offline.OfflinePayAutoCancelSettingReadService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class NormalOrderCreatePrePersistEnrichmentService {

	private final NormalOrderMemberGetPointsService normalOrderMemberGetPointsService;
	private final OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	private final cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort presaleCartPort;
	private final NormalOrderPresaleEnrichmentService presaleEnrichmentService;
	private final NormalOrderNumericIdService normalOrderNumericIdService;

	private final OfflinePayAutoCancelSettingReadService offlinePayAutoCancelSettingReadService;

	@Value("${ecshopx.request-field.oem-shuyun:false}")
	private boolean oemShuyun;

	public NormalOrderCreatePrePersistEnrichmentService(
			NormalOrderMemberGetPointsService normalOrderMemberGetPointsService,
			OrderValiditySettingRedisReadService orderValiditySettingRedisReadService,
			cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort presaleCartPort,
			NormalOrderPresaleEnrichmentService presaleEnrichmentService,
			NormalOrderNumericIdService normalOrderNumericIdService,
			OfflinePayAutoCancelSettingReadService offlinePayAutoCancelSettingReadService) {
		this.normalOrderMemberGetPointsService = normalOrderMemberGetPointsService;
		this.orderValiditySettingRedisReadService = orderValiditySettingRedisReadService;
		this.presaleCartPort = presaleCartPort;
		this.presaleEnrichmentService = presaleEnrichmentService;
		this.normalOrderNumericIdService = normalOrderNumericIdService;
		this.offlinePayAutoCancelSettingReadService = offlinePayAutoCancelSettingReadService;
	}

	/**
	 * 预售分支（ECX-10797 编排挂载）：锁定预售额度、回填订单预售列；
	 * 上下文暂存 params 供 postCommit 落支付节点。非预售购物车无操作。
	 */
	@SuppressWarnings("unchecked")
	private void applyPresaleIfNeeded(NormalOrderCreateParams p, Map<String, Object> od) {
		if (!presaleCartPort.isPresaleCart(p)) {
			return;
		}
		ensurePresaleOrderIdBeforeLimitReserve(od);
		cn.shopex.ecshopx.common.order.normal.PresaleOrderContext ctx = presaleCartPort.lockPresaleStock(p);
		presaleEnrichmentService.enrichOrderData(od, ctx);
		Map<String, Object> pr = p.getParams();
		if (pr != null) {
			pr.put("presale_context", ctx);
		}
	}

	/** 预售限购占坑需要 order_id；order_new 创单路径未走结算预览预分配，与 persistOrder 的 preassigned 口径一致。 */
	private void ensurePresaleOrderIdBeforeLimitReserve(Map<String, Object> od) {
		if (longVal(od.get("order_id"), 0L) > 0L) {
			return;
		}
		long userId = longVal(od.get("user_id"), 0L);
		if (userId <= 0L) {
			return;
		}
		long orderId = normalOrderNumericIdService.generate(userId);
		od.put("order_id", orderId);
	}

	@SuppressWarnings("unchecked")
	public void applyBeforePersist(NormalOrderCreateParams p) {
		Map<String, Object> od = p.getOrderData();
		if (od == null || od.isEmpty()) {
			return;
		}
		Map<String, Object> pr = p.getParams();
		if (pr != null && pr.get("source_from") != null) {
			od.put("source_from", pr.get("source_from"));
		}
		od.put("get_point_type", 1);
		applyPresaleIfNeeded(p, od);
		applyCostFees(od);
		applyAutoCancelTimeFromFinalPayType(od, pr);

		long companyId = longVal(od.get("company_id"), 0L);
		long userId = longVal(od.get("user_id"), 0L);
		String orderType = stringVal(od.get("order_type"));
		if (!oemShuyun && userId > 0L && "normal".equals(orderType)) {
			normalOrderMemberGetPointsService.applyMemberGetPoints(companyId, od);
		}
	}

	/** 落库前按最终 pay_type 重算，避免结算预填的一年窗口被误保留到在线支付单。 */
	private void applyAutoCancelTimeFromFinalPayType(Map<String, Object> od, Map<String, Object> pr) {
		long companyId = longVal(od.get("company_id"), 0L);
		if (companyId <= 0L) {
			return;
		}
		String payType = stringVal(pr != null ? pr.get("pay_type") : null);
		if (!StringUtils.hasText(payType)) {
			payType = stringVal(od.get("pay_type"));
		}
		Map<String, Object> setting = orderValiditySettingRedisReadService.readPlatformSetting(companyId);
		Map<String, Object> offlineSetting = offlinePayAutoCancelSettingReadService.readSetting(companyId);
		long base = longVal(od.get("create_time"), 0L);
		if (base <= 0L) {
			base = OrderAutoCancelTimeSupport.epochNow();
		}
		long deadline =
				OrderAutoCancelTimeSupport.deadlineFromFinalPayType(payType, setting, offlineSetting, base);
		od.put("auto_cancel_time", deadline);
	}

	@SuppressWarnings("unchecked")
	private static void applyCostFees(Map<String, Object> od) {
		Object itemsRaw = od.get("items");
		if (!(itemsRaw instanceof List<?> itemList)) {
			od.put("cost_fee", 0);
			return;
		}
		long orderCostFee = 0L;
		for (Object o : itemList) {
			if (!(o instanceof Map<?, ?> rowRaw)) {
				continue;
			}
			Map<String, Object> line = (Map<String, Object>) rowRaw;
			int num = intVal(line.get("num"), 1);
			int unitCost = intVal(line.get("cost_price"), 0);
			int lineCostFee = unitCost * num;
			line.put("cost_fee", lineCostFee);
			orderCostFee += lineCostFee;
		}
		od.put("cost_fee", orderCostFee > 0L ? orderCostFee : 0L);
	}

	private static long longVal(Object v, long def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int intVal(Object v, int def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static String stringVal(Object v) {
		return v == null ? "" : v.toString().trim();
	}
}
