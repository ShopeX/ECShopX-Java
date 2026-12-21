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

package cn.shopex.ecshopx.orders.service.admin;

import cn.shopex.ecshopx.aftersales.service.AftersalesShopPartialCancelCreateService;
import cn.shopex.ecshopx.common.dispatch.SendAfterSaleWaitDealNoticeJobDispatchPublisher;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.AftersalesPresaleRefundScopePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminNormalOrderPartialCancelService {

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final SupplierOrderMapper supplierOrderMapper;
	private final AftersalesShopPartialCancelCreateService aftersalesShopPartialCancelCreateService;
	private final OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;
	private final SendAfterSaleWaitDealNoticeJobDispatchPublisher sendAfterSaleWaitDealNoticeJobDispatchPublisher;
	private final PlatformSelfSubCancelSupport platformSelfSubCancelSupport;
	private final PartialDeliveryFulfillmentReconcileService partialDeliveryFulfillmentReconcileService;
	private final AftersalesPresaleRefundScopePort aftersalesPresaleRefundScopePort;

	public AdminNormalOrderPartialCancelService(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			SupplierOrderMapper supplierOrderMapper,
			AftersalesShopPartialCancelCreateService aftersalesShopPartialCancelCreateService,
			OrderValiditySettingRedisReadService orderValiditySettingRedisReadService,
			SendAfterSaleWaitDealNoticeJobDispatchPublisher sendAfterSaleWaitDealNoticeJobDispatchPublisher,
			PlatformSelfSubCancelSupport platformSelfSubCancelSupport,
			PartialDeliveryFulfillmentReconcileService partialDeliveryFulfillmentReconcileService,
			AftersalesPresaleRefundScopePort aftersalesPresaleRefundScopePort) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.supplierOrderMapper = supplierOrderMapper;
		this.aftersalesShopPartialCancelCreateService = aftersalesShopPartialCancelCreateService;
		this.orderValiditySettingRedisReadService = orderValiditySettingRedisReadService;
		this.sendAfterSaleWaitDealNoticeJobDispatchPublisher = sendAfterSaleWaitDealNoticeJobDispatchPublisher;
		this.platformSelfSubCancelSupport = platformSelfSubCancelSupport;
		this.partialDeliveryFulfillmentReconcileService = partialDeliveryFulfillmentReconcileService;
		this.aftersalesPresaleRefundScopePort = aftersalesPresaleRefundScopePort;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> execute(
			long companyId,
			String operatorType,
			long operatorId,
			long supplierId,
			long userId,
			long orderId,
			String reasonText) {
		NormalOrders order =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.eq(NormalOrders::getUserId, userId)
								.last("LIMIT 1"));
		if (order == null) {
			throw new ResourceException("订单号为" + orderId + "的订单不存在");
		}
		if (!"PAYED".equalsIgnoreCase(safe(order.getOrderStatus()))) {
			throw new ResourceException("订单状态不能申请取消");
		}
		if (!"PARTAIL".equalsIgnoreCase(safe(order.getDeliveryStatus()))) {
			throw new ResourceException("非部分发货订单不能取消");
		}
		if (order.getType() != null
				&& order.getType() == 1
				&& "approved".equalsIgnoreCase(safe(order.getAuditStatus()))) {
			throw new ResourceException("订单已审核成功，不能取消");
		}

		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.eq(NormalOrdersItems::getOrderId, orderId));
		List<Map<String, Object>> detail = new ArrayList<>();
		for (NormalOrdersItems it : items) {
			if (supplierId > 0) {
				long sid = it.getSupplierId() == null ? 0L : it.getSupplierId();
				if (sid != supplierId) {
					continue;
				}
			}
			int n = it.getNum() == null ? 0 : it.getNum();
			int delivered = it.getDeliveryItemNum() == null ? 0 : it.getDeliveryItemNum();
			int cancelNum = n - delivered;
			if (cancelNum > 0) {
				Map<String, Object> row = new LinkedHashMap<>();
				row.put("id", it.getId());
				row.put("num", cancelNum);
				detail.add(row);
			}
		}
		if (detail.isEmpty()) {
			throw new ResourceException("没有可退款商品");
		}

		// 预售已发货部分取消（ECX-10653 / F-207）：定金不可退时按节点快照封顶
		Optional<AftersalesPresaleRefundScopePort.PresaleRefundScope> presaleScope =
				aftersalesPresaleRefundScopePort.resolveScope(companyId, orderId);
		Map<String, Object> result =
				aftersalesShopPartialCancelCreateService.createForShopPartialCancel(
						companyId,
						orderId,
						userId,
						supplierId,
						operatorType,
						operatorId,
						reasonText,
						detail,
						presaleScope.map(AftersalesPresaleRefundScopePort.PresaleRefundScope::refundableCash)
								.orElse(null),
						presaleScope.map(AftersalesPresaleRefundScopePort.PresaleRefundScope::refundablePoint)
								.orElse(null));

		long aftersalesBn = longVal(result.get("aftersales_bn"));
		sendAfterSaleWaitDealNoticeJobDispatchPublisher.publish(companyId, aftersalesBn);
		for (Map<String, Object> d : detail) {
			long itemId = longVal(d.get("id"));
			int addNum = intVal(d.get("num"));
			NormalOrdersItems row =
					normalOrdersItemsMapper.selectOne(
							new LambdaQueryWrapper<NormalOrdersItems>()
									.eq(NormalOrdersItems::getId, itemId)
									.last("LIMIT 1"));
			if (row != null) {
				int existing = row.getCancelItemNum() == null ? 0 : row.getCancelItemNum();
				int delivered = row.getDeliveryItemNum() == null ? 0 : row.getDeliveryItemNum();
				LambdaUpdateWrapper<NormalOrdersItems> iu = new LambdaUpdateWrapper<>();
				iu.eq(NormalOrdersItems::getId, itemId)
						.eq(NormalOrdersItems::getCancelItemNum, existing)
						.eq(NormalOrdersItems::getDeliveryItemNum, delivered)
						.apply(
								"IFNULL(num,0) - IFNULL(delivery_item_num,0) - IFNULL(cancel_item_num,0) >= {0}",
								addNum)
						.set(NormalOrdersItems::getCancelItemNum, existing + addNum);
				int rows = normalOrdersItemsMapper.update(null, iu);
				if (rows <= 0) {
					throw new ResourceException("可取消数量不足");
				}
			}
		}
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.set(NormalOrders::getCancelResourcePending, 1));

		if (supplierId > 0) {
			// 只收口当前供应商子单；主单是否进待收货由整单明细是否全部处理完决定（见下方 reconcile）
			String supOrderStatus = "CANCEL";
			for (NormalOrdersItems it : items) {
				if ((it.getSupplierId() == null ? 0L : it.getSupplierId()) != supplierId) {
					continue;
				}
				int delivered = it.getDeliveryItemNum() == null ? 0 : it.getDeliveryItemNum();
				if (delivered > 0) {
					supOrderStatus = "WAIT_BUYER_CONFIRM";
					break;
				}
			}
			LambdaUpdateWrapper<SupplierOrder> su = new LambdaUpdateWrapper<>();
			su.eq(SupplierOrder::getCompanyId, companyId)
					.eq(SupplierOrder::getOrderId, orderId)
					.eq(SupplierOrder::getSupplierId, supplierId)
					.set(SupplierOrder::getOrderStatus, supOrderStatus);
			supplierOrderMapper.update(null, su);
		} else {
			// 平台/店铺取消剩余未发：收口各供应商子单
			platformSelfSubCancelSupport.finalizeSupplierOrdersAfterRemainingCancelPass(companyId, orderId);
		}
		// 单供/多供统一：仅当全部明细已发或已取消时，reconcile 才把主单推进待收货
		partialDeliveryFulfillmentReconcileService.reconcileIfFullyProcessed(companyId, orderId);

		boolean auto =
				Boolean.TRUE.equals(orderValiditySettingRedisReadService.readPlatformSetting(companyId).get("auto_aftersales"));
		if (auto && aftersalesBn > 0) {
			int rf = intVal(result.get("refund_fee"));
			int rp = intVal(result.get("refund_point"));
			aftersalesShopPartialCancelCreateService.autoApproveOnlyRefund(
					companyId,
					aftersalesBn,
					rf,
					rp,
					0,
					operatorType,
					operatorId,
					userId);
		}

		return result;
	}

	private static String safe(String s) {
		return s == null ? "" : s.trim();
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int intVal(Object o) {
		if (o == null) {
			return 0;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
