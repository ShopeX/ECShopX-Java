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

/**
 * 订单资源行（库存 / 限购路由用）。
 *
 * @param orderItemId    订单行 ID
 * @param itemId         SKU（items.item_id）
 * @param qty            本动作数量
 * @param poolType       库存池类型，如 PLATFORM、DISTRIBUTOR、SUPPLIER、POINTSMALL、SECKILL、GROUP
 * @param distributorId  门店 ID 或活动上下文 ID（由工厂解释）
 * @param supplierId     供应商 ID，或活动 ID（seckill / group / 内购，由 orderClass 与工厂约定）
 * @param storePoolNum   双来源分摊的门店池数量（冻结后可回写）
 * @param receiptType    配送方式
 * @param orderClass     订单种类 normal / seckill / groups / pointsmall 等
 * @param presale        是否预售独立池
 * @param gift           是否赠品
 */
public class OrderResourceLine {

	private final long orderItemId;
	private final long itemId;
	private final int qty;
	private final String poolType;
	private final long distributorId;
	private final long supplierId;
	private int storePoolNum;

	/** 双来源冻结后是否已回写分摊（含 store_pool_num=0 的全仓情形）。 */
	private boolean storePoolSplitPersisted;

	private final String receiptType;
	private final String orderClass;
	private final boolean presale;
	private final boolean gift;
	private final String orderItemType;

	public OrderResourceLine(
			long orderItemId,
			long itemId,
			int qty,
			String poolType,
			long distributorId,
			long supplierId,
			int storePoolNum,
			String receiptType,
			String orderClass,
			boolean presale,
			boolean gift) {
		this(
				orderItemId,
				itemId,
				qty,
				poolType,
				distributorId,
				supplierId,
				storePoolNum,
				receiptType,
				orderClass,
				presale,
				gift,
				gift ? "gift" : "normal");
	}

	public OrderResourceLine(
			long orderItemId,
			long itemId,
			int qty,
			String poolType,
			long distributorId,
			long supplierId,
			int storePoolNum,
			String receiptType,
			String orderClass,
			boolean presale,
			boolean gift,
			String orderItemType) {
		this.orderItemId = orderItemId;
		this.itemId = itemId;
		this.qty = qty;
		this.poolType = poolType == null ? "" : poolType.trim();
		this.distributorId = distributorId;
		this.supplierId = supplierId;
		this.storePoolNum = storePoolNum;
		this.receiptType = receiptType == null ? "" : receiptType.trim();
		this.orderClass = orderClass == null ? "" : orderClass.trim();
		this.presale = presale;
		this.gift = gift;
		String type = orderItemType == null ? "" : orderItemType.trim();
		this.orderItemType = type.isEmpty() ? (gift ? "gift" : "normal") : type;
	}

	public long getOrderItemId() {
		return orderItemId;
	}

	public long getItemId() {
		return itemId;
	}

	public int getQty() {
		return qty;
	}

	public String getPoolType() {
		return poolType;
	}

	public long getDistributorId() {
		return distributorId;
	}

	public long getSupplierId() {
		return supplierId;
	}

	public int getStorePoolNum() {
		return storePoolNum;
	}

	public void setStorePoolNum(int storePoolNum) {
		this.storePoolNum = storePoolNum;
	}

	public boolean isStorePoolSplitPersisted() {
		return storePoolSplitPersisted;
	}

	public void setStorePoolSplitPersisted(boolean storePoolSplitPersisted) {
		this.storePoolSplitPersisted = storePoolSplitPersisted;
	}

	public String getReceiptType() {
		return receiptType;
	}

	public String getOrderClass() {
		return orderClass;
	}

	public boolean isPresale() {
		return presale;
	}

	public boolean isGift() {
		return gift;
	}

	public String getOrderItemType() {
		return orderItemType;
	}
}
