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

import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/**
 * 冻结后把规则/单池分摊写回订单行。对齐旧 {@code persistRulePoolSplit}：
 * 双来源用 freeze 写入的 storePoolNum；门店池 store_pool_num=qty；店务仓配为 0。
 */
@Service
public class OrderRulePoolSplitPersister {

	private final NormalOrdersItemsMapper normalOrdersItemsMapper;

	public OrderRulePoolSplitPersister(NormalOrdersItemsMapper normalOrdersItemsMapper) {
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
	}

	public void persist(long companyId, long orderId, List<OrderResourceLine> lines) {
		if (lines == null || lines.isEmpty() || companyId <= 0L || orderId <= 0L) {
			return;
		}
		for (OrderResourceLine line : lines) {
			if (line == null) {
				continue;
			}
			Split split = resolveSplit(line);
			if (split == null) {
				continue;
			}
			line.setStorePoolNum(split.storePoolNum());
			LambdaUpdateWrapper<NormalOrdersItems> uw = new LambdaUpdateWrapper<NormalOrdersItems>()
					.eq(NormalOrdersItems::getOrderId, orderId)
					.eq(NormalOrdersItems::getCompanyId, companyId)
					.set(NormalOrdersItems::getStorePoolNum, split.storePoolNum())
					.set(NormalOrdersItems::getIsTotalStore, split.totalStore());
			if (line.getOrderItemId() > 0L) {
				uw.eq(NormalOrdersItems::getId, line.getOrderItemId());
			} else if (line.getItemId() > 0L) {
				uw.eq(NormalOrdersItems::getItemId, line.getItemId());
				String orderItemType = line.getOrderItemType();
				if (orderItemType != null && !orderItemType.isBlank()) {
					uw.eq(NormalOrdersItems::getOrderItemType, orderItemType);
				} else {
					continue;
				}
			} else {
				continue;
			}
			normalOrdersItemsMapper.update(null, uw);
			line.setStorePoolSplitPersisted(true);
		}
	}

	private static Split resolveSplit(OrderResourceLine line) {
		String pool = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		if ("LIMIT".equals(pool) || "SECKILL_QUOTA".equals(pool)) {
			return null;
		}
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			int storePoolNum = line.getStorePoolNum();
			return new Split(storePoolNum, storePoolNum < line.getQty());
		}
		if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
			return new Split(line.getQty(), false);
		}
		if ("PLATFORM".equals(pool) && "shopadmin".equalsIgnoreCase(line.getOrderClass())) {
			return new Split(0, true);
		}
		return null;
	}

	private record Split(int storePoolNum, boolean totalStore) {}
}
