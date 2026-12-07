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

package cn.shopex.ecshopx.orders.service.offline;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OfflinePayment;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OfflinePaymentMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;

/**
 * Marks pending offline bank-transfer vouchers as canceled when the parent order is canceled.
 */
@Service
public class OfflinePaymentMarkCanceledOnOrderCancelService {

	private final OfflinePaymentMapper offlinePaymentMapper;
	private final NormalOrdersMapper normalOrdersMapper;

	public OfflinePaymentMarkCanceledOnOrderCancelService(
			OfflinePaymentMapper offlinePaymentMapper, NormalOrdersMapper normalOrdersMapper) {
		this.offlinePaymentMapper = offlinePaymentMapper;
		this.normalOrdersMapper = normalOrdersMapper;
	}

	/**
	 * {@code check_status} 0 → 9 on {@code offline_payment}; {@code offline_payment_status} 0 → 9 on the order row.
	 */
	public void markCanceledIfPending(long companyId, long orderId) {
		offlinePaymentMapper.update(
				null,
				new LambdaUpdateWrapper<OfflinePayment>()
						.eq(OfflinePayment::getCompanyId, companyId)
						.eq(OfflinePayment::getOrderId, orderId)
						.eq(OfflinePayment::getCheckStatus, 0)
						.set(OfflinePayment::getCheckStatus, 9));
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, companyId)
						.eq(NormalOrders::getOrderId, orderId)
						.eq(NormalOrders::getOfflinePaymentStatus, 0)
						.set(NormalOrders::getOfflinePaymentStatus, 9));
	}
}