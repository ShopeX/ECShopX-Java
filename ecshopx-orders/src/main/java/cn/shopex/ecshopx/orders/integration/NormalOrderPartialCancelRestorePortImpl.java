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

package cn.shopex.ecshopx.orders.integration;

import cn.shopex.ecshopx.aftersales.domain.AftersalesDetail;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesDetailMapper;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.NormalOrderPartialCancelRestorePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class NormalOrderPartialCancelRestorePortImpl implements NormalOrderPartialCancelRestorePort {

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderCancelResourceReleaseService orderCancelResourceReleaseService;
	private final AftersalesDetailMapper aftersalesDetailMapper;

	public NormalOrderPartialCancelRestorePortImpl(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderCancelResourceReleaseService orderCancelResourceReleaseService,
			AftersalesDetailMapper aftersalesDetailMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderCancelResourceReleaseService = orderCancelResourceReleaseService;
		this.aftersalesDetailMapper = aftersalesDetailMapper;
	}

	@Override
	public void partialCancelRestore(long companyId, long orderId, boolean onApprove) {
		partialCancelRestore(companyId, orderId, onApprove, 0L);
	}

	@Override
	public void partialCancelRestore(long companyId, long orderId, boolean onApprove, long aftersalesBn) {
		NormalOrders order =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId));
		if (order == null) {
			throw new ResourceException("订单数据异常");
		}
		if (!onApprove) {
			normalOrdersMapper.update(
					null,
					new LambdaUpdateWrapper<NormalOrders>()
							.eq(NormalOrders::getCompanyId, companyId)
							.eq(NormalOrders::getOrderId, orderId)
							.set(NormalOrders::getOrderStatus, "PAYED"));
			Map<Long, Integer> rejectedQty = thisApprovalQty(companyId, aftersalesBn);
			List<NormalOrdersItems> items =
					normalOrdersItemsMapper.selectList(
							new LambdaQueryWrapper<NormalOrdersItems>()
									.eq(NormalOrdersItems::getCompanyId, companyId)
									.eq(NormalOrdersItems::getOrderId, orderId));
			if (items != null) {
				for (NormalOrdersItems item : items) {
					if (item == null || item.getId() == null) {
						continue;
					}
					int rejected = Math.max(0, rejectedQty.getOrDefault(item.getId(), 0));
					if (rejected <= 0) {
						continue;
					}
					rejectCancelQty(item, rejected);
				}
			}
			return;
		}
		orderCancelResourceReleaseService.releaseAlreadyCanceledQty(
				companyId, orderId, thisApprovalQty(companyId, aftersalesBn));
	}

	private void rejectCancelQty(NormalOrdersItems item, int rejected) {
		NormalOrdersItems current = item;
		for (int attempt = 0; attempt < 3; attempt++) {
			int currentCancel = current.getCancelItemNum() == null ? 0 : current.getCancelItemNum();
			int currentDelivery = current.getDeliveryItemNum() == null ? 0 : current.getDeliveryItemNum();
			int kept = Math.max(0, currentCancel - rejected);
			int rows =
					normalOrdersItemsMapper.update(
							null,
							new LambdaUpdateWrapper<NormalOrdersItems>()
									.eq(NormalOrdersItems::getId, current.getId())
									.apply("IFNULL(cancel_item_num,0) = {0}", currentCancel)
									.apply("IFNULL(delivery_item_num,0) = {0}", currentDelivery)
									.set(NormalOrdersItems::getCancelItemNum, kept));
			if (rows > 0) {
				return;
			}
			NormalOrdersItems fresh =
					normalOrdersItemsMapper.selectOne(
							new LambdaQueryWrapper<NormalOrdersItems>()
									.eq(NormalOrdersItems::getId, current.getId())
									.last("LIMIT 1"));
			if (fresh == null) {
				throw new ResourceException("订单明细不存在");
			}
			int freshCancel = fresh.getCancelItemNum() == null ? 0 : fresh.getCancelItemNum();
			if (freshCancel == kept) {
				return;
			}
			current = fresh;
		}
		throw new ResourceException("部分取消驳回更新失败");
	}

	private Map<Long, Integer> thisApprovalQty(long companyId, long aftersalesBn) {
		Map<Long, Integer> qtyByItemId = new LinkedHashMap<>();
		if (aftersalesBn <= 0L || aftersalesDetailMapper == null) {
			return qtyByItemId;
		}
		List<AftersalesDetail> details =
				aftersalesDetailMapper.selectList(
						new LambdaQueryWrapper<AftersalesDetail>()
								.eq(AftersalesDetail::getCompanyId, companyId)
								.eq(AftersalesDetail::getAftersalesBn, aftersalesBn));
		if (details == null) {
			return qtyByItemId;
		}
		for (AftersalesDetail detail : details) {
			if (detail == null || detail.getSubOrderId() == null || detail.getSubOrderId() <= 0L) {
				continue;
			}
			int num = detail.getNum() == null ? 0 : detail.getNum();
			if (num <= 0) {
				continue;
			}
			qtyByItemId.merge(detail.getSubOrderId(), num, Integer::sum);
		}
		return qtyByItemId;
	}
}
