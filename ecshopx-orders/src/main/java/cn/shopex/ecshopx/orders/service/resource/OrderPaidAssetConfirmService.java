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

package cn.shopex.ecshopx.orders.service.resource;

import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单已支付提交后，在独立事务中确认仍待确认的券/积分/限购。
 */
@Service
public class OrderPaidAssetConfirmService {

	private final OrderCouponResourcePort orderCouponResourcePort;
	private final OrderPointResourcePort orderPointResourcePort;
	private final OrderQuotaResourcePort orderQuotaResourcePort;

	public OrderPaidAssetConfirmService(
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort) {
		this.orderCouponResourcePort = orderCouponResourcePort;
		this.orderPointResourcePort = orderPointResourcePort;
		this.orderQuotaResourcePort = orderQuotaResourcePort;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public void confirmUnconfirmedPaidOrderAssets(long companyId, long userId, long orderId, int point) {
		if (orderCouponResourcePort.hasUnconfirmedCoupon(companyId, userId, orderId)) {
			orderCouponResourcePort.confirmCoupon(companyId, userId, orderId);
		}
		if (point > 0 && orderPointResourcePort.hasUnconfirmedPoint(companyId, userId, orderId, point)) {
			orderPointResourcePort.confirmPoint(companyId, userId, orderId, point);
		}
		if (orderQuotaResourcePort.hasUnconfirmedQuota(companyId, orderId)) {
			orderQuotaResourcePort.confirmQuota(companyId, orderId);
		}
	}
}
