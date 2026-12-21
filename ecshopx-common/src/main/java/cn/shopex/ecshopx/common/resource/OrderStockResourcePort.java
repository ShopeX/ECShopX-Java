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

package cn.shopex.ecshopx.common.resource;

import java.util.List;

/**
 * 订单库存资源：冻结、履约扣账、释放冻结、商家改账面。
 */
public interface OrderStockResourcePort {

	void freezeStock(long companyId, long orderId, List<OrderResourceLine> lines);

	void fulfillStock(long companyId, long orderId, List<OrderResourceLine> lines);

	void releaseStock(long companyId, long orderId, List<OrderResourceLine> lines);

	void adjustBookStock(long companyId, long itemId, long distributorId, int bookStore);

	/** 对应库存池冻结量仍覆盖本次待释放数量。 */
	default boolean hasFrozenCovering(long companyId, long orderId, List<OrderResourceLine> lines) {
		return false;
	}
}