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

package cn.shopex.ecshopx.orders.service.normal.shopadmin;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateMemberTaskExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePersistencePort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePostCommitPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreatePrePersistEnrichmentService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderMarkdownApplyService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import cn.shopex.ecshopx.orders.service.resource.OrderRulePoolSplitPersister;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShopadminNormalOrderCreateTransactionalRunner {

	private static final Pattern CN_ID_CARD =
			Pattern.compile("^[1-9]\\d{5}(19|20)\\d{2}[01]\\d[0123]\\d\\d{3}[xX\\d]$");

	private final NormalOrderPointDeductFormatter normalOrderPointDeductFormatter;
	private final NormalOrderMarkdownApplyService normalOrderMarkdownApplyService;
	private final NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService;
	private final OrderCreatePersistencePort orderCreatePersistencePort;
	private final OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort;
	private final OrderCreatePostCommitPort orderCreatePostCommitPort;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderStockResourcePort orderStockResourcePort;
	private final OrderCouponResourcePort orderCouponResourcePort;
	private final OrderPointResourcePort orderPointResourcePort;
	private final OrderQuotaResourcePort orderQuotaResourcePort;
	private final OrderRulePoolSplitPersister orderRulePoolSplitPersister;

	public ShopadminNormalOrderCreateTransactionalRunner(
			NormalOrderPointDeductFormatter normalOrderPointDeductFormatter,
			NormalOrderMarkdownApplyService normalOrderMarkdownApplyService,
			NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService,
			OrderCreatePersistencePort orderCreatePersistencePort,
			OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort,
			OrderCreatePostCommitPort orderCreatePostCommitPort,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderStockResourcePort orderStockResourcePort,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort,
			OrderRulePoolSplitPersister orderRulePoolSplitPersister) {
		this.normalOrderPointDeductFormatter = normalOrderPointDeductFormatter;
		this.normalOrderMarkdownApplyService = normalOrderMarkdownApplyService;
		this.normalOrderCreatePrePersistEnrichmentService = normalOrderCreatePrePersistEnrichmentService;
		this.orderCreatePersistencePort = orderCreatePersistencePort;
		this.orderCreateMemberTaskExtendPort = orderCreateMemberTaskExtendPort;
		this.orderCreatePostCommitPort = orderCreatePostCommitPort;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
		this.orderRulePoolSplitPersister = orderRulePoolSplitPersister;
	}

	@Transactional(rollbackFor = Exception.class)
	public void runInTransaction(NormalOrderCreateParams p, HttpServletRequest request) {
		preparePricingSnapshot(p);
		persistPreparedSnapshot(p);
	}

	/** 店务延迟建单：计价/改价/积分抵扣已在写缓存前完成，此处不得扣库存。 */
	public void preparePricingSnapshot(NormalOrderCreateParams p) {
		applyCrossBorderIdentityIfNeeded(p);
		normalOrderPointDeductFormatter.applyIfNeeded(p);
		normalOrderMarkdownApplyService.applyIfMarkdownPresent(p);
		normalOrderCreatePrePersistEnrichmentService.applyBeforePersist(p);
		orderCreateMemberTaskExtendPort.applyBeforePersist(p);
	}

	@Transactional(rollbackFor = Exception.class)
	public void persistPreparedSnapshot(NormalOrderCreateParams p) {
		persistPreparedSnapshot(p, false);
	}

	/**
	 * @param resourcesAlreadyOccupied when true, stock/coupon/point/quota were frozen at collection and
	 *     will be confirmed by {@link cn.shopex.ecshopx.orders.service.checkout.OrderCheckoutResourceService#confirmAfterOrder}.
	 */
	@Transactional(rollbackFor = Exception.class)
	public void persistPreparedSnapshot(NormalOrderCreateParams p, boolean resourcesAlreadyOccupied) {
		orderCreatePersistencePort.persistOrder(p);
		List<OrderResourceLine> lines = orderResourceLineFactory.fromCreateParams(p);
		long companyId = companyIdOf(p);
		long userId = userIdOf(p);
		long orderId = orderIdOf(p);
		if (!resourcesAlreadyOccupied) {
			orderStockResourcePort.freezeStock(companyId, orderId, lines);
			orderCouponResourcePort.freezeCoupon(companyId, userId, orderId, orderResourceLineFactory.couponCodesOf(p));
			orderPointResourcePort.freezePoint(companyId, userId, orderId, pointOf(p));
			orderQuotaResourcePort.reserveQuota(companyId, userId, orderId, lines);
		}
		persistRulePoolSplit(p, lines);
		if (!resourcesAlreadyOccupied) {
			orderCouponResourcePort.confirmCoupon(companyId, userId, orderId);
			orderPointResourcePort.confirmPoint(companyId, userId, orderId, pointOf(p));
			orderQuotaResourcePort.confirmQuota(companyId, orderId);
		}
		orderCreatePostCommitPort.runAfterOrderInsert(p);
	}

	private void persistRulePoolSplit(NormalOrderCreateParams p, List<OrderResourceLine> lines) {
		orderRulePoolSplitPersister.persist(companyIdOf(p), orderIdOf(p), lines);
	}

	private static void applyCrossBorderIdentityIfNeeded(NormalOrderCreateParams p) {
		Map<String, Object> pr = p.getParams();
		if (!pr.containsKey("iscrossborder")) {
			return;
		}
		if (intFrom(pr.get("iscrossborder")) != 1) {
			return;
		}
		String identityId = String.valueOf(pr.getOrDefault("identity_id", "")).trim();
		if (!CN_ID_CARD.matcher(identityId).matches()) {
			throw new ResourceException("身份证格式错误");
		}
		Map<String, Object> od = p.getOrderData();
		od.put("identity_id", identityId);
		od.put("identity_name", String.valueOf(pr.getOrDefault("identity_name", "")));
		od.put("type", 1);
	}

	private static long companyIdOf(NormalOrderCreateParams p) {
		return firstLong(
				p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("company_id"),
				p.getOrderData() == null ? null : p.getOrderData().get("company_id"),
				p.getParams() == null ? null : p.getParams().get("company_id"));
	}

	private static long userIdOf(NormalOrderCreateParams p) {
		return firstLong(
				p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("user_id"),
				p.getOrderData() == null ? null : p.getOrderData().get("user_id"),
				p.getParams() == null ? null : p.getParams().get("user_id"));
	}

	private static long orderIdOf(NormalOrderCreateParams p) {
		return firstLong(
				p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("order_id"),
				p.getOrderData() == null ? null : p.getOrderData().get("order_id"));
	}

	private static int pointOf(NormalOrderCreateParams p) {
		return p.getOrderData() == null ? 0 : intFrom(p.getOrderData().get("point_use"));
	}

	private static long firstLong(Object... values) {
		for (Object v : values) {
			long n = longFrom(v);
			if (n > 0L) {
				return n;
			}
		}
		return 0L;
	}

	private static long longFrom(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int intFrom(Object v) {
		if (v == null) {
			return 0;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
