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

	/** 嵌套释放回滚后丢弃尚未提交的 Redis 可售缓存更新。 */
	default void discardUncommittedReleaseCache() {}

	/** DB 冻结已释放，但 Redis 可售缓存仍低于账面减冻结。 */
	default boolean hasUnreleasedReleaseCache(long companyId, OrderResourceLine line) {
		return false;
	}

	/** 将落后的 Redis 可售缓存同步为当前 DB 可用库存，不重复增加。 */
	default void syncReleaseCacheIfBehind(long companyId, List<OrderResourceLine> lines) {}

	void adjustBookStock(long companyId, long itemId, long distributorId, int bookStore);

	/** 对应库存池冻结量仍覆盖本次待释放数量。 */
	default boolean hasFrozenCovering(long companyId, long orderId, List<OrderResourceLine> lines) {
		return false;
	}

	/**
	 * 共享池冻结中，扣除未完成订单剩余冻结后，本行可安全重试释放的数量。
	 * {@code explainedOpenFreeze} 为未完成订单在同一库存池上的剩余冻结之和。
	 */
	default int leftoverReleaseQty(
			long companyId, OrderResourceLine line, int explainedOpenFreeze) {
		return 0;
	}

	/**
	 * 双来源 leftover：门店池与仓库池分别计算 surplus 后合成释放行。
	 * 默认返回 {@code null}，由调用方回退到总量 leftover。
	 */
	default OrderResourceLine leftoverDualReleaseLine(
			long companyId, OrderResourceLine line, int explainedStoreFreeze, int explainedWarehouseFreeze) {
		return null;
	}

	default int leftoverReleaseQty(
			long companyId,
			OrderResourceLine line,
			int explainedStoreFreeze,
			int explainedWarehouseFreeze) {
		OrderResourceLine dual =
				leftoverDualReleaseLine(companyId, line, explainedStoreFreeze, explainedWarehouseFreeze);
		return dual == null ? 0 : Math.max(0, dual.getQty());
	}

	/** 两行是否路由到同一冻结库存池。 */
	default boolean sharesFrozenPool(
			long companyId, OrderResourceLine leftover, OrderResourceLine open) {
		return leftover != null
				&& open != null
				&& leftover.getItemId() > 0L
				&& leftover.getItemId() == open.getItemId();
	}

	/**
	 * 平台 SKU 关联的供应商货品 ID；无则 0。与 DUAL 仓段及 SUPPLIER 冻结路由一致。
	 */
	default long supplierItemIdOfPlatformItem(long companyId, long itemId) {
		return 0L;
	}

	/** 读取订单行路由到的库存池当前冻结量；池不存在或读取失败时抛出 {@link cn.shopex.ecshopx.common.exception.ResourceException}。 */
	default int readFrozen(long companyId, OrderResourceLine line) {
		return 0;
	}

	/** 与冻结路由一致的库存池键，用于迁移/对账汇总。 */
	default String stockFreezeBucketKey(long companyId, OrderResourceLine line) {
		return line == null ? "" : String.valueOf(line.getItemId());
	}

	/**
	 * 上线迁移：把尚未入账的剩余占用同时加回账面并写入冻结（可用不变）。{@code gapQty} 须为正。
	 */
	default void migrateLegacyOpenFreeze(long companyId, OrderResourceLine line, int gapQty) {}
}