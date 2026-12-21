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

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.NormalOrderPartialCancelRestorePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;

@Service
public class NormalOrderPartialCancelRestorePortImpl implements NormalOrderPartialCancelRestorePort {

	private final NormalOrdersMapper normalOrdersMapper;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderCancelResourceReleaseService orderCancelResourceReleaseService;

	public NormalOrderPartialCancelRestorePortImpl(
			NormalOrdersMapper normalOrdersMapper,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderCancelResourceReleaseService orderCancelResourceReleaseService) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderCancelResourceReleaseService = orderCancelResourceReleaseService;
	}

	@Override
	public void partialCancelRestore(long companyId, long orderId, boolean onApprove) {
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
			normalOrdersItemsMapper.update(
					null,
					new LambdaUpdateWrapper<NormalOrdersItems>()
							.eq(NormalOrdersItems::getOrderId, orderId)
							.set(NormalOrdersItems::getCancelItemNum, 0));
			return;
		}
		orderCancelResourceReleaseService.releaseAlreadyCanceledQty(companyId, orderId);
	}
}
