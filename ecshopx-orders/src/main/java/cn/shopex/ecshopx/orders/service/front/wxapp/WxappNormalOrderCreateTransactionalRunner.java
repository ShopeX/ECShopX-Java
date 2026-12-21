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

package cn.shopex.ecshopx.orders.service.front.wxapp;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateEmployeePurchaseExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateGroupsExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreateMemberTaskExtendPort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePersistencePort;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePostCommitPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderCreatePrePersistEnrichmentService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderMarkdownApplyService;
import cn.shopex.ecshopx.orders.service.normal.create.NormalOrderPointDeductFormatter;
import cn.shopex.ecshopx.orders.service.resource.OrderResourceLineFactory;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WxappNormalOrderCreateTransactionalRunner {

	private static final Pattern CN_ID_CARD =
			Pattern.compile("^[1-9]\\d{5}(19|20)\\d{2}[01]\\d[0123]\\d\\d{3}[xX\\d]$");

	private final NormalOrderPointDeductFormatter normalOrderPointDeductFormatter;
	private final NormalOrderMarkdownApplyService normalOrderMarkdownApplyService;
	private final NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService;
	private final OrderCreatePersistencePort orderCreatePersistencePort;
	private final OrderCreateGroupsExtendPort orderCreateGroupsExtendPort;
	private final OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort;
	private final OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort;
	private final OrderCreatePostCommitPort orderCreatePostCommitPort;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderResourceLineFactory orderResourceLineFactory;
	private final OrderStockResourcePort orderStockResourcePort;
	private final OrderCouponResourcePort orderCouponResourcePort;
	private final OrderPointResourcePort orderPointResourcePort;
	private final OrderQuotaResourcePort orderQuotaResourcePort;

	public WxappNormalOrderCreateTransactionalRunner(
			NormalOrderPointDeductFormatter normalOrderPointDeductFormatter,
			NormalOrderMarkdownApplyService normalOrderMarkdownApplyService,
			NormalOrderCreatePrePersistEnrichmentService normalOrderCreatePrePersistEnrichmentService,
			OrderCreatePersistencePort orderCreatePersistencePort,
			OrderCreateGroupsExtendPort orderCreateGroupsExtendPort,
			OrderCreateMemberTaskExtendPort orderCreateMemberTaskExtendPort,
			OrderCreateEmployeePurchaseExtendPort orderCreateEmployeePurchaseExtendPort,
			OrderCreatePostCommitPort orderCreatePostCommitPort,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderResourceLineFactory orderResourceLineFactory,
			OrderStockResourcePort orderStockResourcePort,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort) {
		this.normalOrderPointDeductFormatter = normalOrderPointDeductFormatter;
		this.normalOrderMarkdownApplyService = normalOrderMarkdownApplyService;
		this.normalOrderCreatePrePersistEnrichmentService = normalOrderCreatePrePersistEnrichmentService;
		this.orderCreatePersistencePort = orderCreatePersistencePort;
		this.orderCreateGroupsExtendPort = orderCreateGroupsExtendPort;
		this.orderCreateMemberTaskExtendPort = orderCreateMemberTaskExtendPort;
		this.orderCreateEmployeePurchaseExtendPort = orderCreateEmployeePurchaseExtendPort;
		this.orderCreatePostCommitPort = orderCreatePostCommitPort;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderResourceLineFactory = orderResourceLineFactory;
		this.orderStockResourcePort = orderStockResourcePort;
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
	}

	@Transactional(rollbackFor = Exception.class)
	public void runInTransaction(NormalOrderCreateParams p, HttpServletRequest request) {
		applyCrossBorderIdentityIfNeeded(p);
		normalOrderPointDeductFormatter.applyIfNeeded(p);
		normalOrderMarkdownApplyService.applyIfMarkdownPresent(p);
		normalOrderCreatePrePersistEnrichmentService.applyBeforePersist(p);
		orderCreateMemberTaskExtendPort.applyBeforePersist(p);
		orderCreatePersistencePort.persistOrder(p);
		orderCreateGroupsExtendPort.applyAfterOrderInsert(p);
		orderCreateEmployeePurchaseExtendPort.applyAfterOrderInsert(p);
		List<OrderResourceLine> lines = orderResourceLineFactory.fromCreateParams(p);
		long companyId = companyIdOf(p);
		long userId = userIdOf(p);
		long orderId = orderIdOf(p);
		if (!isEmployeePurchase(p)) {
			orderStockResourcePort.freezeStock(companyId, orderId, lines);
		}
		orderCouponResourcePort.freezeCoupon(companyId, userId, orderId, couponCodesOf(p));
		orderPointResourcePort.freezePoint(companyId, userId, orderId, pointOf(p));
		orderQuotaResourcePort.reserveQuota(companyId, userId, orderId, lines);
		persistRulePoolSplit(p, lines);
		if (totalFeeOf(p) == 0) {
			orderCouponResourcePort.confirmCoupon(companyId, userId, orderId);
			orderPointResourcePort.confirmPoint(companyId, userId, orderId, pointOf(p));
			orderQuotaResourcePort.confirmQuota(companyId, orderId);
		}
		orderCreatePostCommitPort.runAfterOrderInsert(p);
	}

	/**
	 * 冻结后把双来源分摊写回订单行（store_pool_num），并标记 storePoolSplitPersisted。
	 */
	private void persistRulePoolSplit(NormalOrderCreateParams p, List<OrderResourceLine> lines) {
		if (lines == null || lines.isEmpty()) {
			return;
		}
		long orderId = orderIdOf(p);
		long companyId = companyIdOf(p);
		if (orderId <= 0L || companyId <= 0L) {
			return;
		}
		for (OrderResourceLine line : lines) {
			if (line == null) {
				continue;
			}
			String pool = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
			if (!"DUAL".equals(pool) && !"MERGED".equals(pool)) {
				continue;
			}
			LambdaUpdateWrapper<NormalOrdersItems> uw = new LambdaUpdateWrapper<NormalOrdersItems>()
					.eq(NormalOrdersItems::getOrderId, orderId)
					.eq(NormalOrdersItems::getCompanyId, companyId)
					.set(NormalOrdersItems::getStorePoolNum, line.getStorePoolNum())
					.set(NormalOrdersItems::getIsTotalStore, line.getStorePoolNum() < line.getQty());
			if (line.getOrderItemId() > 0L) {
				uw.eq(NormalOrdersItems::getId, line.getOrderItemId());
			} else if (line.getItemId() > 0L) {
				uw.eq(NormalOrdersItems::getItemId, line.getItemId());
			} else {
				continue;
			}
			normalOrdersItemsMapper.update(null, uw);
			line.setStorePoolSplitPersisted(true);
		}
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
			throw new BadRequestException("身份证格式错误");
		}
		Map<String, Object> od = p.getOrderData();
		od.put("identity_id", identityId);
		od.put("identity_name", String.valueOf(pr.getOrDefault("identity_name", "")));
		od.put("type", 1);
	}

	private List<String> couponCodesOf(NormalOrderCreateParams p) {
		return orderResourceLineFactory.couponCodesOf(p);
	}

	private static boolean isEmployeePurchase(NormalOrderCreateParams p) {
		Map<String, Object> pr = p.getParams();
		Map<String, Object> od = p.getOrderData();
		if (pr != null && "normal_employee_purchase".equals(String.valueOf(pr.getOrDefault("order_type", "")).trim())) {
			return true;
		}
		return od != null && "employee_purchase".equals(String.valueOf(od.getOrDefault("order_class", "")).trim());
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
		Map<String, Object> od = p.getOrderData();
		if (od == null) {
			return 0;
		}
		if ("pointsmall".equals(String.valueOf(od.getOrDefault("order_class", "")).trim())) {
			int orderPoint = intFrom(od.get("point"));
			if (orderPoint > 0) {
				return orderPoint;
			}
		}
		return intFrom(od.get("point_use"));
	}

	private static int totalFeeOf(NormalOrderCreateParams p) {
		Object fromInsert = p.getOrdersInsertResult() == null ? null : p.getOrdersInsertResult().get("total_fee");
		if (fromInsert != null) {
			return intFrom(fromInsert);
		}
		return p.getOrderData() == null ? 0 : intFrom(p.getOrderData().get("total_fee"));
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
