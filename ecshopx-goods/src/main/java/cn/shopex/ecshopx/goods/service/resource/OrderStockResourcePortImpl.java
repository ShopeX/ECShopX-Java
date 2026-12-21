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

package cn.shopex.ecshopx.goods.service.resource;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.common.resource.OrderStockResourcePort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.service.items.ItemStoreService;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemStoreService;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.pointsmall.domain.PointsmallItems;
import cn.shopex.ecshopx.pointsmall.mapper.PointsmallItemsMapper;
import cn.shopex.ecshopx.promotions.domain.PromotionGroupsRelGoods;
import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import cn.shopex.ecshopx.promotions.mapper.PromotionGroupsRelGoodsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.mapper.SupplierItemsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class OrderStockResourcePortImpl implements OrderStockResourcePort {

	private static final Logger log = LoggerFactory.getLogger(OrderStockResourcePortImpl.class);

	private static final Object RELEASE_CACHE_RESOURCE = new Object();

	private enum StockAction {
		FREEZE,
		FULFILL,
		RELEASE,
		MIGRATE_LEGACY
	}

	private final ItemsMapper itemsMapper;
	private final DistributorItemsMapper distributorItemsMapper;
	private final SupplierItemsMapper supplierItemsMapper;
	private final PointsmallItemsMapper pointsmallItemsMapper;
	private final SeckillRelGoodsMapper seckillRelGoodsMapper;
	private final PromotionGroupsRelGoodsMapper promotionGroupsRelGoodsMapper;
	private final JdbcTemplate jdbcTemplate;
	private final ItemStoreService itemStoreService;
	private final SupplierItemStoreService supplierItemStoreService;
	private final OnlineRuleInventoryService onlineRuleInventoryService;
	private final StringRedisTemplate companysRedisTemplate;

	private int lastBook;
	private int lastFrozen;

	public OrderStockResourcePortImpl(
			ItemsMapper itemsMapper,
			DistributorItemsMapper distributorItemsMapper,
			SupplierItemsMapper supplierItemsMapper,
			PointsmallItemsMapper pointsmallItemsMapper,
			SeckillRelGoodsMapper seckillRelGoodsMapper,
			PromotionGroupsRelGoodsMapper promotionGroupsRelGoodsMapper,
			JdbcTemplate jdbcTemplate,
			ItemStoreService itemStoreService,
			SupplierItemStoreService supplierItemStoreService,
			OnlineRuleInventoryService onlineRuleInventoryService,
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate) {
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.supplierItemsMapper = supplierItemsMapper;
		this.pointsmallItemsMapper = pointsmallItemsMapper;
		this.seckillRelGoodsMapper = seckillRelGoodsMapper;
		this.promotionGroupsRelGoodsMapper = promotionGroupsRelGoodsMapper;
		this.jdbcTemplate = jdbcTemplate;
		this.itemStoreService = itemStoreService;
		this.supplierItemStoreService = supplierItemStoreService;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
		this.companysRedisTemplate = companysRedisTemplate;
	}

	int lastBook() {
		return lastBook;
	}

	int lastFrozen() {
		return lastFrozen;
	}

	@Override
	@Transactional
	public void freezeStock(long companyId, long orderId, List<OrderResourceLine> lines) {
		applyLines(companyId, orderId, lines, StockAction.FREEZE);
	}

	@Override
	@Transactional
	public void fulfillStock(long companyId, long orderId, List<OrderResourceLine> lines) {
		applyLines(companyId, orderId, lines, StockAction.FULFILL);
	}

	@Override
	@Transactional
	public void releaseStock(long companyId, long orderId, List<OrderResourceLine> lines) {
		applyLines(companyId, orderId, lines, StockAction.RELEASE);
		flushReleaseCacheAfterCommit(companyId, orderId);
	}

	@Override
	public void discardUncommittedReleaseCache() {
		PendingReleaseCache pending = currentPendingReleaseCache();
		if (pending != null) {
			pending.actions.clear();
		}
	}

	@Override
	public boolean hasUnreleasedReleaseCache(long companyId, OrderResourceLine line) {
		if (line == null || line.getQty() <= 0 || line.getItemId() <= 0L) {
			return false;
		}
		String poolSkip = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		if ("LIMIT".equals(poolSkip) || "SECKILL_QUOTA".equals(poolSkip) || line.isPresale()) {
			return false;
		}
		return releaseCacheBehind(companyId, line);
	}

	@Override
	public void syncReleaseCacheIfBehind(long companyId, List<OrderResourceLine> lines) {
		if (lines == null || lines.isEmpty()) {
			return;
		}
		for (OrderResourceLine line : lines) {
			if (!hasUnreleasedReleaseCache(companyId, line)) {
				continue;
			}
			OrderResourceLine toSync = line;
			scheduleReleaseCache(
					() -> {
						if (hasUnreleasedReleaseCache(companyId, toSync)) {
							syncReleaseCache(companyId, toSync);
						}
					});
		}
	}

	@Override
	@Transactional
	public void adjustBookStock(long companyId, long itemId, long distributorId, int bookStore) {
		if (itemStoreService != null) {
			itemStoreService.adjustBookStock(companyId, itemId, bookStore, distributorId);
		}
	}

	@Override
	public int leftoverReleaseQty(long companyId, OrderResourceLine line, int explainedOpenFreeze) {
		if (line == null || line.getQty() <= 0 || line.getItemId() <= 0L) {
			return 0;
		}
		String poolSkip = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		if ("LIMIT".equals(poolSkip) || "SECKILL_QUOTA".equals(poolSkip)) {
			return 0;
		}
		String pool = poolSkip;
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			OrderResourceLine dual =
					leftoverDualReleaseLine(companyId, line, explainedOpenFreeze, explainedOpenFreeze);
			return dual == null ? 0 : Math.max(0, dual.getQty());
		}
		int surplus = Math.max(0, frozenOf(companyId, line) - Math.max(0, explainedOpenFreeze));
		return Math.min(line.getQty(), surplus);
	}

	@Override
	public OrderResourceLine leftoverDualReleaseLine(
			long companyId, OrderResourceLine line, int explainedStoreFreeze, int explainedWarehouseFreeze) {
		if (line == null || line.getQty() <= 0 || line.getItemId() <= 0L) {
			return null;
		}
		String pool = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		if (!"DUAL".equals(pool) && !"MERGED".equals(pool)) {
			return null;
		}
		int storeNeed = Math.min(line.getQty(), Math.max(0, line.getStorePoolNum()));
		int warehouseNeed = Math.max(0, line.getQty() - storeNeed);
		int storeFrozen = 0;
		if (line.getDistributorId() > 0L) {
			storeFrozen =
					intVal(loadDistributorItems(companyId, line.getDistributorId(), line.getItemId()).getStoreFrozen());
		}
		long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
		int warehouseFrozen =
				supplierItemId > 0L
						? intVal(loadSupplierItems(companyId, supplierItemId).getStoreFrozen())
						: intVal(loadItems(companyId, line.getItemId()).getStoreFrozen());
		int storeSurplus = Math.max(0, storeFrozen - Math.max(0, explainedStoreFreeze));
		int warehouseSurplus = Math.max(0, warehouseFrozen - Math.max(0, explainedWarehouseFreeze));
		int storeQty = Math.min(storeNeed, storeSurplus);
		int warehouseQty = Math.min(warehouseNeed, warehouseSurplus);
		int qty = storeQty + warehouseQty;
		if (qty <= 0) {
			return null;
		}
		OrderResourceLine copy =
				new OrderResourceLine(
						line.getOrderItemId(),
						line.getItemId(),
						qty,
						line.getPoolType(),
						line.getDistributorId(),
						line.getSupplierId(),
						storeQty,
						line.getReceiptType(),
						line.getOrderClass(),
						line.isPresale(),
						line.isGift(),
						line.getOrderItemType());
		copy.setStorePoolSplitPersisted(line.isStorePoolSplitPersisted());
		return copy;
	}

	@Override
	public boolean sharesFrozenPool(long companyId, OrderResourceLine leftover, OrderResourceLine open) {
		if (leftover == null || open == null || leftover.getItemId() <= 0L || open.getItemId() <= 0L) {
			return false;
		}
		if (leftover.getItemId() != open.getItemId()) {
			return false;
		}
		return frozenPoolKey(companyId, leftover).equals(frozenPoolKey(companyId, open))
				|| dualTouches(leftover, open);
	}

	private String frozenPoolKey(long companyId, OrderResourceLine line) {
		if (line.isPresale()) {
			long supplierItemId = 0L;
			try {
				supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
			} catch (RuntimeException ignored) {
				supplierItemId = 0L;
			}
			return supplierItemId > 0L ? "PRESALE_SUPPLIER:" + supplierItemId : "PRESALE_PLATFORM:" + line.getItemId();
		}
		String orderClass = line.getOrderClass() == null ? "" : line.getOrderClass().toLowerCase(Locale.ROOT);
		if ("pointsmall".equals(orderClass) || "POINTSMALL".equalsIgnoreCase(line.getPoolType())) {
			return "POINTSMALL:" + line.getItemId();
		}
		if ("seckill".equals(orderClass)) {
			return "SECKILL:" + line.getSupplierId() + ":" + line.getItemId();
		}
		if ("groups".equals(orderClass)) {
			return "GROUP:" + line.getSupplierId() + ":" + line.getItemId();
		}
		if ("employee_purchase".equals(orderClass) || "normal_employee_purchase".equals(orderClass)) {
			if (line.getSupplierId() > 0L) {
				return "EMPLOYEE:" + line.getSupplierId() + ":" + line.getItemId();
			}
			return "PLATFORM:" + line.getItemId();
		}
		String pool = line.getPoolType() == null ? "" : line.getPoolType().toUpperCase(Locale.ROOT);
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			return "DUAL:" + line.getDistributorId() + ":" + line.getItemId();
		}
		if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
			return "DISTRIBUTOR:" + line.getDistributorId() + ":" + line.getItemId();
		}
		if ("SUPPLIER".equals(pool)) {
			long supplierItemId = line.getSupplierId();
			try {
				supplierItemId = resolveSupplierItemId(companyId, line);
			} catch (RuntimeException ignored) {
				supplierItemId = line.getSupplierId();
			}
			return "SUPPLIER:" + supplierItemId;
		}
		return "PLATFORM:" + line.getItemId();
	}

	private static boolean dualTouches(OrderResourceLine leftover, OrderResourceLine open) {
		String left = leftover.getPoolType() == null ? "" : leftover.getPoolType().toUpperCase(Locale.ROOT);
		String right = open.getPoolType() == null ? "" : open.getPoolType().toUpperCase(Locale.ROOT);
		boolean leftDual = "DUAL".equals(left) || "MERGED".equals(left);
		boolean rightDual = "DUAL".equals(right) || "MERGED".equals(right);
		if (!leftDual && !rightDual) {
			return false;
		}
		if (leftover.isPresale() || open.isPresale()) {
			return false;
		}
		String leftClass = leftover.getOrderClass() == null ? "" : leftover.getOrderClass().toLowerCase(Locale.ROOT);
		String rightClass = open.getOrderClass() == null ? "" : open.getOrderClass().toLowerCase(Locale.ROOT);
		if ("seckill".equals(leftClass)
				|| "seckill".equals(rightClass)
				|| "groups".equals(leftClass)
				|| "groups".equals(rightClass)
				|| "pointsmall".equals(leftClass)
				|| "pointsmall".equals(rightClass)) {
			return false;
		}
		boolean leftStore = leftDual || "DISTRIBUTOR".equals(left) || "SHOP".equals(left);
		boolean rightStore = rightDual || "DISTRIBUTOR".equals(right) || "SHOP".equals(right);
		boolean leftWarehouse =
				leftDual || "PLATFORM".equals(left) || "SUPPLIER".equals(left) || left.isEmpty();
		boolean rightWarehouse =
				rightDual || "PLATFORM".equals(right) || "SUPPLIER".equals(right) || right.isEmpty();
		if (leftStore && rightStore && leftover.getDistributorId() == open.getDistributorId()) {
			return true;
		}
		return leftWarehouse && rightWarehouse;
	}

	@Override
	public String stockFreezeBucketKey(long companyId, OrderResourceLine line) {
		if (line == null) {
			return "";
		}
		return frozenPoolKey(companyId, line);
	}

	@Override
	public long supplierItemIdOfPlatformItem(long companyId, long itemId) {
		if (itemId <= 0L) {
			return 0L;
		}
		return supplierItemIdOfPlatform(companyId, itemId);
	}

	@Override
	public int readFrozen(long companyId, OrderResourceLine line) {
		if (line == null || line.getItemId() <= 0L) {
			return 0;
		}
		return frozenOf(companyId, line);
	}

	@Override
	@Transactional
	public void migrateLegacyOpenFreeze(long companyId, OrderResourceLine line, int gapQty) {
		if (line == null || gapQty <= 0 || line.getItemId() <= 0L) {
			return;
		}
		OrderResourceLine gapLine = copyLine(line, gapQty, line.getPoolType());
		applyLines(companyId, 0L, List.of(gapLine), StockAction.MIGRATE_LEGACY);
	}

	@Override
	public boolean hasFrozenCovering(long companyId, long orderId, List<OrderResourceLine> lines) {
		if (lines == null || lines.isEmpty()) {
			return false;
		}
		for (OrderResourceLine line : lines) {
			if (line == null || line.getQty() <= 0 || line.getItemId() <= 0L) {
				continue;
			}
			String poolSkip = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
			if ("LIMIT".equals(poolSkip) || "SECKILL_QUOTA".equals(poolSkip)) {
				continue;
			}
			try {
				if (frozenOf(companyId, line) >= line.getQty()) {
					return true;
				}
			} catch (RuntimeException ignored) {
				// 池不存在时视为该行冻结已不覆盖
			}
		}
		return false;
	}

	private int frozenOf(long companyId, OrderResourceLine line) {
		if (line.isPresale()) {
			long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
			if (supplierItemId > 0L) {
				return intVal(loadSupplierItems(companyId, supplierItemId).getPresaleStockFrozen());
			}
			return intVal(loadItems(companyId, line.getItemId()).getPresaleStockFrozen());
		}
		String orderClass = line.getOrderClass() == null ? "" : line.getOrderClass().toLowerCase(Locale.ROOT);
		if ("pointsmall".equals(orderClass)) {
			PointsmallItems row = pointsmallItemsMapper.selectOne(new LambdaQueryWrapper<PointsmallItems>()
					.eq(PointsmallItems::getCompanyId, companyId)
					.eq(PointsmallItems::getItemId, line.getItemId())
					.last("LIMIT 1"));
			if (row == null) {
				throw new ResourceException("积分商品库存池不存在");
			}
			return intVal(row.getStoreFrozen());
		}
		if ("seckill".equals(orderClass)) {
			SeckillRelGoods row = seckillRelGoodsMapper.selectOne(new LambdaQueryWrapper<SeckillRelGoods>()
					.eq(SeckillRelGoods::getCompanyId, companyId)
					.eq(SeckillRelGoods::getSeckillId, line.getSupplierId())
					.eq(SeckillRelGoods::getItemId, line.getItemId())
					.last("LIMIT 1"));
			if (row == null) {
				throw new ResourceException("秒杀库存池不存在");
			}
			return intVal(row.getActivityStoreFrozen());
		}
		if ("groups".equals(orderClass)) {
			PromotionGroupsRelGoods row = promotionGroupsRelGoodsMapper.selectOne(
					new LambdaQueryWrapper<PromotionGroupsRelGoods>()
							.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
							.eq(PromotionGroupsRelGoods::getGroupsActivityId, line.getSupplierId())
							.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
							.last("LIMIT 1"));
			if (row == null) {
				throw new ResourceException("拼团库存池不存在");
			}
			return intVal(row.getActivityStoreFrozen());
		}
		if ("employee_purchase".equals(orderClass) || "normal_employee_purchase".equals(orderClass)) {
			long activityId = line.getSupplierId();
			if (activityId <= 0L) {
				return intVal(loadItems(companyId, line.getItemId()).getStoreFrozen());
			}
			if (jdbcTemplate == null) {
				throw new ResourceException("内购库存池读取失败");
			}
			try {
				Integer frozen = jdbcTemplate.queryForObject(
						"SELECT activity_store_frozen FROM employee_purchase_activity_items "
								+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
						Integer.class,
						companyId,
						activityId,
						line.getItemId());
				if (frozen == null) {
					throw new ResourceException("内购库存池不存在");
				}
				return intVal(frozen);
			} catch (EmptyResultDataAccessException ex) {
				throw new ResourceException("内购库存池不存在");
			}
		}
		String pool = line.getPoolType() == null ? "" : line.getPoolType().toUpperCase(Locale.ROOT);
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			int storeFrozen = 0;
			if (line.getDistributorId() > 0L) {
				storeFrozen = intVal(
						loadDistributorItems(companyId, line.getDistributorId(), line.getItemId()).getStoreFrozen());
			}
			long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
			int warehouseFrozen =
					supplierItemId > 0L
							? intVal(loadSupplierItems(companyId, supplierItemId).getStoreFrozen())
							: intVal(loadItems(companyId, line.getItemId()).getStoreFrozen());
			return storeFrozen + warehouseFrozen;
		}
		if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
			return intVal(loadDistributorItems(companyId, line.getDistributorId(), line.getItemId()).getStoreFrozen());
		}
		if ("SUPPLIER".equals(pool)) {
			return intVal(loadSupplierItems(companyId, resolveSupplierItemId(companyId, line)).getStoreFrozen());
		}
		if ("POINTSMALL".equals(pool)) {
			PointsmallItems row = pointsmallItemsMapper.selectOne(new LambdaQueryWrapper<PointsmallItems>()
					.eq(PointsmallItems::getCompanyId, companyId)
					.eq(PointsmallItems::getItemId, line.getItemId())
					.last("LIMIT 1"));
			if (row == null) {
				throw new ResourceException("积分商品库存池不存在");
			}
			return intVal(row.getStoreFrozen());
		}
		return intVal(loadItems(companyId, line.getItemId()).getStoreFrozen());
	}

	private void applyLines(long companyId, long orderId, List<OrderResourceLine> lines, StockAction action) {
		if (lines == null || lines.isEmpty()) {
			return;
		}
		for (OrderResourceLine line : lines) {
			if (line == null || line.getQty() <= 0 || line.getItemId() <= 0L) {
				continue;
			}
			String poolSkip = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
			if ("LIMIT".equals(poolSkip) || "SECKILL_QUOTA".equals(poolSkip)) {
				continue;
			}
			if (line.isPresale()) {
				applyPresale(companyId, line, action);
				continue;
			}
			String orderClass = line.getOrderClass().toLowerCase(Locale.ROOT);
			if ("pointsmall".equals(orderClass)) {
				applyPointsmall(companyId, line, action);
				continue;
			}
			if ("seckill".equals(orderClass)) {
				applySeckill(companyId, line, action);
				continue;
			}
			if ("groups".equals(orderClass)) {
				applyGroup(companyId, line, action);
				continue;
			}
			if ("employee_purchase".equals(orderClass) || "normal_employee_purchase".equals(orderClass)) {
				applyEmployeeActivity(companyId, line, action);
				continue;
			}
			String pool = line.getPoolType().toUpperCase(Locale.ROOT);
			if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
				applyDualSource(companyId, line, action);
				continue;
			}
			if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
				applyDistributorPool(companyId, line, action);
				continue;
			}
			if ("SUPPLIER".equals(pool)) {
				applySupplierPool(companyId, line, action);
				continue;
			}
			if ("POINTSMALL".equals(pool)) {
				applyPointsmall(companyId, line, action);
				continue;
			}
			applyPlatformPool(companyId, line, action);
		}
	}

	private void applyPlatformPool(long companyId, OrderResourceLine line, StockAction action) {
		Items row = loadItems(companyId, line.getItemId());
		int book = intVal(row.getStore());
		int frozen = intVal(row.getStoreFrozen());
		int qty = line.getQty();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, line.getItemId())
								.apply("store - store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
				adjustPlatformRedis(line.getItemId(), -qty, 0L);
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, line.getItemId())
								.apply("store_frozen >= {0}", qty)
								.setSql("store = store - " + qty + ", store_frozen = store_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, line.getItemId())
								.apply("store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
				scheduleReleaseCache(() -> adjustPlatformRedis(line.getItemId(), qty, 0L));
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, line.getItemId())
								.setSql("store = store + " + qty + ", store_frozen = store_frozen + " + qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applyDistributorPool(long companyId, OrderResourceLine line, StockAction action) {
		long distributorId = line.getDistributorId();
		if (distributorId <= 0L) {
			throw new ResourceException("门店库存不足");
		}
		DistributorItems row = loadDistributorItems(companyId, distributorId, line.getItemId());
		int book = intVal(row.getStore());
		int frozen = intVal(row.getStoreFrozen());
		int qty = line.getQty();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(distributorItemsMapper.update(
						null,
						new LambdaUpdateWrapper<DistributorItems>()
								.eq(DistributorItems::getCompanyId, companyId)
								.eq(DistributorItems::getDistributorId, distributorId)
								.eq(DistributorItems::getItemId, line.getItemId())
								.apply("store - store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
				adjustPlatformRedis(line.getItemId(), -qty, distributorId);
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(distributorItemsMapper.update(
						null,
						new LambdaUpdateWrapper<DistributorItems>()
								.eq(DistributorItems::getCompanyId, companyId)
								.eq(DistributorItems::getDistributorId, distributorId)
								.eq(DistributorItems::getItemId, line.getItemId())
								.apply("store_frozen >= {0}", qty)
								.setSql("store = store - " + qty + ", store_frozen = store_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(distributorItemsMapper.update(
						null,
						new LambdaUpdateWrapper<DistributorItems>()
								.eq(DistributorItems::getCompanyId, companyId)
								.eq(DistributorItems::getDistributorId, distributorId)
								.eq(DistributorItems::getItemId, line.getItemId())
								.apply("store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
				scheduleReleaseCache(() -> adjustPlatformRedis(line.getItemId(), qty, distributorId));
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(distributorItemsMapper.update(
						null,
						new LambdaUpdateWrapper<DistributorItems>()
								.eq(DistributorItems::getCompanyId, companyId)
								.eq(DistributorItems::getDistributorId, distributorId)
								.eq(DistributorItems::getItemId, line.getItemId())
								.setSql("store = store + " + qty + ", store_frozen = store_frozen + " + qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applySupplierPool(long companyId, OrderResourceLine line, StockAction action) {
		long supplierItemId = resolveSupplierItemId(companyId, line);
		SupplierItems row = loadSupplierItems(companyId, supplierItemId);
		int book = intVal(row.getStore());
		int frozen = intVal(row.getStoreFrozen());
		int qty = line.getQty();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.apply("store - store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
				adjustSupplierRedis(supplierItemId, -qty);
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.apply("store_frozen >= {0}", qty)
								.setSql("store = store - " + qty + ", store_frozen = store_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.apply("store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
				scheduleReleaseCache(() -> adjustSupplierRedis(supplierItemId, qty));
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.setSql("store = store + " + qty + ", store_frozen = store_frozen + " + qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applyDualSource(long companyId, OrderResourceLine line, StockAction action) {
		if (onlineRuleInventoryService == null) {
			throw new ResourceException("商品库存不足");
		}
		long distributorId = line.getDistributorId();
		int need = line.getQty();
		if (action != StockAction.FREEZE
				&& action != StockAction.MIGRATE_LEGACY
				&& need > 0
				&& !line.isStorePoolSplitPersisted()) {
			throw new ResourceException("双来源库存分摊未回写");
		}
		int storeQty;
		int warehouseQty;
		if (action == StockAction.FREEZE) {
			EffectiveSource src = onlineRuleInventoryService.effectiveSource(companyId, distributorId, line.getItemId());
			int storeAvail =
					src.storeEnabled() && distributorId > 0L
							? availableDistributor(companyId, distributorId, line.getItemId())
							: 0;
			int warehouseAvail = src.warehouseEnabled() ? availablePlatformOrSupplier(companyId, line.getItemId()) : 0;
			if (storeAvail + warehouseAvail < need) {
				throw new ResourceException("商品库存不足");
			}
			int storePart;
			if (src.storeFirst()) {
				storePart = Math.min(storeAvail, need);
			} else {
				int warehousePart = Math.min(warehouseAvail, need);
				storePart = need - warehousePart;
			}
			line.setStorePoolNum(storePart);
			line.setStorePoolSplitPersisted(true);
			storeQty = storePart;
			warehouseQty = need - storeQty;
		} else {
			storeQty = Math.min(need, Math.max(0, line.getStorePoolNum()));
			warehouseQty = need - storeQty;
		}
		if (storeQty > 0) {
			OrderResourceLine storeLine = copyLine(line, storeQty, "DISTRIBUTOR");
			applyDistributorPool(companyId, storeLine, action);
		}
		if (warehouseQty > 0) {
			long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
			String pool = supplierItemId > 0L ? "SUPPLIER" : "PLATFORM";
			OrderResourceLine whLine = copyLine(line, warehouseQty, pool);
			if ("SUPPLIER".equals(pool)) {
				applySupplierPool(companyId, whLine, action);
			} else {
				applyPlatformPool(companyId, whLine, action);
			}
		}
	}

	private OrderResourceLine copyLine(OrderResourceLine source, int qty, String poolType) {
		return new OrderResourceLine(
				source.getOrderItemId(),
				source.getItemId(),
				qty,
				poolType,
				source.getDistributorId(),
				source.getSupplierId(),
				source.getStorePoolNum(),
				source.getReceiptType(),
				source.getOrderClass(),
				source.isPresale(),
				source.isGift(),
				source.getOrderItemType());
	}

	private void applyPresale(long companyId, OrderResourceLine line, StockAction action) {
		long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
		if (supplierItemId > 0L) {
			applySupplierPresale(companyId, supplierItemId, line, action);
			return;
		}
		Items row = loadItems(companyId, line.getItemId());
		int book = intVal(row.getPresaleStock());
		int frozen = intVal(row.getPresaleStockFrozen());
		mutatePresaleItems(companyId, line.getItemId(), book, frozen, line.getQty(), action);
	}

	private void applySupplierPresale(long companyId, long supplierItemId, OrderResourceLine line, StockAction action) {
		SupplierItems row = loadSupplierItems(companyId, supplierItemId);
		int book = intVal(row.getPresaleStock());
		int frozen = intVal(row.getPresaleStockFrozen());
		int qty = line.getQty();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.apply("presale_stock - presale_stock_frozen >= {0}", qty)
								.setSql("presale_stock_frozen = presale_stock_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.apply("presale_stock_frozen >= {0}", qty)
								.setSql(
										"presale_stock = presale_stock - " + qty + ", presale_stock_frozen = presale_stock_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.apply("presale_stock_frozen >= {0}", qty)
								.setSql("presale_stock_frozen = presale_stock_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(supplierItemsMapper.update(
						null,
						new LambdaUpdateWrapper<SupplierItems>()
								.eq(SupplierItems::getCompanyId, companyId)
								.eq(SupplierItems::getItemId, supplierItemId)
								.setSql(
										"presale_stock = presale_stock + "
												+ qty
												+ ", presale_stock_frozen = presale_stock_frozen + "
												+ qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void mutatePresaleItems(long companyId, long itemId, int book, int frozen, int qty, StockAction action) {
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, itemId)
								.apply("presale_stock - presale_stock_frozen >= {0}", qty)
								.setSql("presale_stock_frozen = presale_stock_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, itemId)
								.apply("presale_stock_frozen >= {0}", qty)
								.setSql(
										"presale_stock = presale_stock - " + qty + ", presale_stock_frozen = presale_stock_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, itemId)
								.apply("presale_stock_frozen >= {0}", qty)
								.setSql("presale_stock_frozen = presale_stock_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(itemsMapper.update(
						null,
						new LambdaUpdateWrapper<Items>()
								.eq(Items::getCompanyId, companyId)
								.eq(Items::getItemId, itemId)
								.setSql(
										"presale_stock = presale_stock + "
												+ qty
												+ ", presale_stock_frozen = presale_stock_frozen + "
												+ qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applyPointsmall(long companyId, OrderResourceLine line, StockAction action) {
		PointsmallItems row = pointsmallItemsMapper.selectOne(new LambdaQueryWrapper<PointsmallItems>()
				.eq(PointsmallItems::getCompanyId, companyId)
				.eq(PointsmallItems::getItemId, line.getItemId())
				.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("商品库存不足");
		}
		int book = intVal(row.getStore());
		int frozen = intVal(row.getStoreFrozen());
		int qty = line.getQty();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(pointsmallItemsMapper.update(
						null,
						new LambdaUpdateWrapper<PointsmallItems>()
								.eq(PointsmallItems::getCompanyId, companyId)
								.eq(PointsmallItems::getItemId, line.getItemId())
								.apply("store - store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
				adjustRedisCounter("pointsmall_item_store:" + line.getItemId(), -qty);
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(pointsmallItemsMapper.update(
						null,
						new LambdaUpdateWrapper<PointsmallItems>()
								.eq(PointsmallItems::getCompanyId, companyId)
								.eq(PointsmallItems::getItemId, line.getItemId())
								.apply("store_frozen >= {0}", qty)
								.setSql("store = store - " + qty + ", store_frozen = store_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(pointsmallItemsMapper.update(
						null,
						new LambdaUpdateWrapper<PointsmallItems>()
								.eq(PointsmallItems::getCompanyId, companyId)
								.eq(PointsmallItems::getItemId, line.getItemId())
								.apply("store_frozen >= {0}", qty)
								.setSql("store_frozen = store_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
				scheduleReleaseCache(() -> adjustRedisCounter("pointsmall_item_store:" + line.getItemId(), qty));
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(pointsmallItemsMapper.update(
						null,
						new LambdaUpdateWrapper<PointsmallItems>()
								.eq(PointsmallItems::getCompanyId, companyId)
								.eq(PointsmallItems::getItemId, line.getItemId())
								.setSql("store = store + " + qty + ", store_frozen = store_frozen + " + qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applySeckill(long companyId, OrderResourceLine line, StockAction action) {
		long seckillId = line.getSupplierId();
		if (seckillId <= 0L) {
			throw new ResourceException("商品库存不足");
		}
		SeckillRelGoods row = seckillRelGoodsMapper.selectOne(new LambdaQueryWrapper<SeckillRelGoods>()
				.eq(SeckillRelGoods::getCompanyId, companyId)
				.eq(SeckillRelGoods::getSeckillId, seckillId)
				.eq(SeckillRelGoods::getItemId, line.getItemId())
				.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("商品库存不足");
		}
		int book = intVal(row.getActivityStore());
		int frozen = intVal(row.getActivityStoreFrozen());
		int qty = line.getQty();
		String redisKey = "seckillActivityItemStore:" + companyId + ":" + seckillId;
		String field = "store_" + line.getItemId();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(seckillRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<SeckillRelGoods>()
								.eq(SeckillRelGoods::getCompanyId, companyId)
								.eq(SeckillRelGoods::getSeckillId, seckillId)
								.eq(SeckillRelGoods::getItemId, line.getItemId())
								.apply("activity_store - activity_store_frozen >= {0}", qty)
								.setSql("activity_store_frozen = activity_store_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
				adjustRedisHash(redisKey, field, -qty);
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(seckillRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<SeckillRelGoods>()
								.eq(SeckillRelGoods::getCompanyId, companyId)
								.eq(SeckillRelGoods::getSeckillId, seckillId)
								.eq(SeckillRelGoods::getItemId, line.getItemId())
								.apply("activity_store_frozen >= {0}", qty)
								.setSql(
										"activity_store = activity_store - " + qty + ", activity_store_frozen = activity_store_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(seckillRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<SeckillRelGoods>()
								.eq(SeckillRelGoods::getCompanyId, companyId)
								.eq(SeckillRelGoods::getSeckillId, seckillId)
								.eq(SeckillRelGoods::getItemId, line.getItemId())
								.apply("activity_store_frozen >= {0}", qty)
								.setSql("activity_store_frozen = activity_store_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
				scheduleReleaseCache(() -> adjustRedisHash(redisKey, field, qty));
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(seckillRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<SeckillRelGoods>()
								.eq(SeckillRelGoods::getCompanyId, companyId)
								.eq(SeckillRelGoods::getSeckillId, seckillId)
								.eq(SeckillRelGoods::getItemId, line.getItemId())
								.setSql(
										"activity_store = activity_store + "
												+ qty
												+ ", activity_store_frozen = activity_store_frozen + "
												+ qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applyGroup(long companyId, OrderResourceLine line, StockAction action) {
		long actId = line.getSupplierId();
		if (actId <= 0L) {
			throw new ResourceException("商品库存不足");
		}
		PromotionGroupsRelGoods row = promotionGroupsRelGoodsMapper.selectOne(new LambdaQueryWrapper<PromotionGroupsRelGoods>()
				.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
				.eq(PromotionGroupsRelGoods::getGroupsActivityId, actId)
				.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
				.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("商品库存不足");
		}
		int book = intVal(row.getActivityStore());
		int frozen = intVal(row.getActivityStoreFrozen());
		int qty = line.getQty();
		String redisKey = "group_item_store:" + actId + ":" + line.getItemId();
		switch (action) {
			case FREEZE -> {
				ensureAvailable(book, frozen, qty);
				assertUpdated(promotionGroupsRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<PromotionGroupsRelGoods>()
								.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
								.eq(PromotionGroupsRelGoods::getGroupsActivityId, actId)
								.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
								.apply("activity_store - activity_store_frozen >= {0}", qty)
								.setSql("activity_store_frozen = activity_store_frozen + " + qty)));
				lastBook = book;
				lastFrozen = frozen + qty;
				adjustRedisCounter(redisKey, -qty);
			}
			case FULFILL -> {
				ensureFrozen(frozen, qty);
				assertUpdated(promotionGroupsRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<PromotionGroupsRelGoods>()
								.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
								.eq(PromotionGroupsRelGoods::getGroupsActivityId, actId)
								.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
								.apply("activity_store_frozen >= {0}", qty)
								.setSql(
										"activity_store = activity_store - " + qty + ", activity_store_frozen = activity_store_frozen - " + qty)));
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				ensureFrozen(frozen, qty);
				assertUpdated(promotionGroupsRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<PromotionGroupsRelGoods>()
								.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
								.eq(PromotionGroupsRelGoods::getGroupsActivityId, actId)
								.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
								.apply("activity_store_frozen >= {0}", qty)
								.setSql("activity_store_frozen = activity_store_frozen - " + qty)));
				lastBook = book;
				lastFrozen = frozen - qty;
				scheduleReleaseCache(() -> adjustRedisCounter(redisKey, qty));
			}
			case MIGRATE_LEGACY -> {
				assertUpdated(promotionGroupsRelGoodsMapper.update(
						null,
						new LambdaUpdateWrapper<PromotionGroupsRelGoods>()
								.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
								.eq(PromotionGroupsRelGoods::getGroupsActivityId, actId)
								.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
								.setSql(
										"activity_store = activity_store + "
												+ qty
												+ ", activity_store_frozen = activity_store_frozen + "
												+ qty)));
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
			default -> throw new IllegalStateException("unexpected action");
		}
	}

	private void applyEmployeeActivity(long companyId, OrderResourceLine line, StockAction action) {
		long activityId = line.getSupplierId();
		if (activityId <= 0L) {
			applyPlatformPool(companyId, line, action);
			return;
		}
		if (jdbcTemplate == null) {
			throw new ResourceException("商品库存不足");
		}
		int book;
		int frozen;
		try {
			book = jdbcTemplate.queryForObject(
					"SELECT activity_store FROM employee_purchase_activity_items "
							+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
					Integer.class,
					companyId,
					activityId,
					line.getItemId());
			frozen = jdbcTemplate.queryForObject(
					"SELECT activity_store_frozen FROM employee_purchase_activity_items "
							+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
					Integer.class,
					companyId,
					activityId,
					line.getItemId());
		} catch (EmptyResultDataAccessException ex) {
			throw new ResourceException("商品库存不足");
		}
		book = intVal(book);
		frozen = intVal(frozen);
		int qty = line.getQty();
		int rows =
				switch (action) {
					case FREEZE -> {
						ensureAvailable(book, frozen, qty);
						yield jdbcTemplate.update(
								"UPDATE employee_purchase_activity_items SET activity_store_frozen = activity_store_frozen + ? "
										+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? "
										+ "AND activity_store - activity_store_frozen >= ?",
								qty,
								companyId,
								activityId,
								line.getItemId(),
								qty);
					}
					case FULFILL -> {
						ensureFrozen(frozen, qty);
						yield jdbcTemplate.update(
								"UPDATE employee_purchase_activity_items SET "
										+ "activity_store = activity_store - ?, activity_store_frozen = activity_store_frozen - ? "
										+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? AND activity_store_frozen >= ?",
								qty,
								qty,
								companyId,
								activityId,
								line.getItemId(),
								qty);
					}
					case RELEASE -> {
						ensureFrozen(frozen, qty);
						yield jdbcTemplate.update(
								"UPDATE employee_purchase_activity_items SET activity_store_frozen = activity_store_frozen - ? "
										+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? AND activity_store_frozen >= ?",
								qty,
								companyId,
								activityId,
								line.getItemId(),
								qty);
					}
					case MIGRATE_LEGACY ->
							jdbcTemplate.update(
									"UPDATE employee_purchase_activity_items SET "
											+ "activity_store = activity_store + ?, activity_store_frozen = activity_store_frozen + ? "
											+ "WHERE company_id = ? AND activity_id = ? AND item_id = ?",
									qty,
									qty,
									companyId,
									activityId,
									line.getItemId());
				};
		assertUpdated(rows);
		final int releaseBook = book;
		final int releaseFrozen = frozen;
		try {
			switch (action) {
				case FREEZE ->
						adjustEmployeeActivityRedis(companyId, activityId, line.getItemId(), book - frozen, -qty);
				case RELEASE ->
						scheduleReleaseCache(
								() ->
										adjustEmployeeActivityRedis(
												companyId,
												activityId,
												line.getItemId(),
												releaseBook - releaseFrozen + qty,
												qty));
				case FULFILL, MIGRATE_LEGACY -> {
					/* Redis 可售缓存不变 */
				}
			}
		} catch (ResourceException ex) {
			if (action == StockAction.FREEZE) {
				jdbcTemplate.update(
						"UPDATE employee_purchase_activity_items SET activity_store_frozen = activity_store_frozen - ? "
								+ "WHERE company_id = ? AND activity_id = ? AND item_id = ?",
						qty,
						companyId,
						activityId,
						line.getItemId());
			}
			throw ex;
		}
		switch (action) {
			case FREEZE -> {
				lastBook = book;
				lastFrozen = frozen + qty;
			}
			case FULFILL -> {
				lastBook = book - qty;
				lastFrozen = frozen - qty;
			}
			case RELEASE -> {
				lastBook = book;
				lastFrozen = frozen - qty;
			}
			case MIGRATE_LEGACY -> {
				lastBook = book + qty;
				lastFrozen = frozen + qty;
			}
		}
	}

	private long resolveSupplierItemId(long companyId, OrderResourceLine line) {
		long fromPlatform = supplierItemIdOfPlatform(companyId, line.getItemId());
		return fromPlatform > 0L ? fromPlatform : line.getSupplierId();
	}

	private long supplierItemIdOfPlatform(long companyId, long itemId) {
		Items item = loadItems(companyId, itemId);
		if (item.getSupplierItemId() != null && item.getSupplierItemId() > 0) {
			return item.getSupplierItemId().longValue();
		}
		return 0L;
	}

	private int availablePlatformOrSupplier(long companyId, long itemId) {
		long supplierItemId = supplierItemIdOfPlatform(companyId, itemId);
		if (supplierItemId > 0L) {
			SupplierItems row = loadSupplierItems(companyId, supplierItemId);
			return Math.max(0, intVal(row.getStore()) - intVal(row.getStoreFrozen()));
		}
		Items row = loadItems(companyId, itemId);
		return Math.max(0, intVal(row.getStore()) - intVal(row.getStoreFrozen()));
	}

	private int availableDistributor(long companyId, long distributorId, long itemId) {
		DistributorItems row = loadDistributorItems(companyId, distributorId, itemId);
		return Math.max(0, intVal(row.getStore()) - intVal(row.getStoreFrozen()));
	}

	private Items loadItems(long companyId, long itemId) {
		Items row = itemsMapper.selectOne(new LambdaQueryWrapper<Items>()
				.eq(Items::getCompanyId, companyId)
				.eq(Items::getItemId, itemId)
				.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("商品库存不足");
		}
		return row;
	}

	private DistributorItems loadDistributorItems(long companyId, long distributorId, long itemId) {
		DistributorItems row = distributorItemsMapper.selectOne(new LambdaQueryWrapper<DistributorItems>()
				.eq(DistributorItems::getCompanyId, companyId)
				.eq(DistributorItems::getDistributorId, distributorId)
				.eq(DistributorItems::getItemId, itemId)
				.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("商品库存不足");
		}
		return row;
	}

	private SupplierItems loadSupplierItems(long companyId, long supplierItemId) {
		SupplierItems row = supplierItemsMapper.selectOne(new LambdaQueryWrapper<SupplierItems>()
				.eq(SupplierItems::getCompanyId, companyId)
				.eq(SupplierItems::getItemId, supplierItemId)
				.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("商品库存不足");
		}
		return row;
	}

	private static void ensureAvailable(int book, int frozen, int qty) {
		if (book - frozen < qty) {
			throw new ResourceException("商品库存不足");
		}
	}

	private static void ensureFrozen(int frozen, int qty) {
		if (frozen < qty) {
			throw new ResourceException("商品库存不足");
		}
	}

	private static void assertUpdated(int rows) {
		if (rows < 1) {
			throw new ResourceException("商品库存不足");
		}
	}

	private static int intVal(Integer v) {
		return v == null ? 0 : v;
	}

	private static int intVal(Long v) {
		return v == null ? 0 : v.intValue();
	}

	private void scheduleReleaseCache(Runnable apply) {
		if (apply == null) {
			return;
		}
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			pendingReleaseCache().actions.add(apply);
			return;
		}
		apply.run();
	}

	private void flushReleaseCacheAfterCommit(long companyId, long orderId) {
		PendingReleaseCache pending = currentPendingReleaseCache();
		if (pending == null || pending.actions.isEmpty() || pending.flushRegistered) {
			return;
		}
		pending.flushRegistered = true;
		pending.companyId = companyId;
		pending.orderId = orderId;
	}

	private PendingReleaseCache pendingReleaseCache() {
		PendingReleaseCache pending = currentPendingReleaseCache();
		if (pending != null) {
			return pending;
		}
		PendingReleaseCache created = new PendingReleaseCache();
		TransactionSynchronizationManager.bindResource(RELEASE_CACHE_RESOURCE, created);
		TransactionSynchronizationManager.registerSynchronization(
				new TransactionSynchronization() {
					@Override
					public void afterCommit() {
						List<Runnable> actions = new ArrayList<>(created.actions);
						created.actions.clear();
						for (Runnable action : actions) {
							try {
								action.run();
							} catch (RuntimeException e) {
								log.error(
										"[stockRelease] Redis available cache update failed after cancel commit, leftover will retry companyId={} orderId={}",
										created.companyId,
										created.orderId,
										e);
							}
						}
					}

					@Override
					public void afterCompletion(int status) {
						TransactionSynchronizationManager.unbindResourceIfPossible(RELEASE_CACHE_RESOURCE);
					}
				});
		return created;
	}

	private static PendingReleaseCache currentPendingReleaseCache() {
		if (!TransactionSynchronizationManager.hasResource(RELEASE_CACHE_RESOURCE)) {
			return null;
		}
		Object resource = TransactionSynchronizationManager.getResource(RELEASE_CACHE_RESOURCE);
		return resource instanceof PendingReleaseCache pending ? pending : null;
	}

	private boolean releaseCacheBehind(long companyId, OrderResourceLine line) {
		String orderClass = line.getOrderClass() == null ? "" : line.getOrderClass().toLowerCase(Locale.ROOT);
		if ("pointsmall".equals(orderClass) || "POINTSMALL".equalsIgnoreCase(line.getPoolType())) {
			PointsmallItems row =
					pointsmallItemsMapper.selectOne(
							new LambdaQueryWrapper<PointsmallItems>()
									.eq(PointsmallItems::getCompanyId, companyId)
									.eq(PointsmallItems::getItemId, line.getItemId())
									.last("LIMIT 1"));
			if (row == null) {
				return false;
			}
			return redisBehind(readRedisValue("pointsmall_item_store:" + line.getItemId()), intVal(row.getStore()) - intVal(row.getStoreFrozen()));
		}
		if ("seckill".equals(orderClass)) {
			SeckillRelGoods row =
					seckillRelGoodsMapper.selectOne(
							new LambdaQueryWrapper<SeckillRelGoods>()
									.eq(SeckillRelGoods::getCompanyId, companyId)
									.eq(SeckillRelGoods::getSeckillId, line.getSupplierId())
									.eq(SeckillRelGoods::getItemId, line.getItemId())
									.last("LIMIT 1"));
			if (row == null) {
				return false;
			}
			return redisBehind(
					readRedisHash("seckillActivityItemStore:" + companyId + ":" + line.getSupplierId(), "store_" + line.getItemId()),
					intVal(row.getActivityStore()) - intVal(row.getActivityStoreFrozen()));
		}
		if ("groups".equals(orderClass)) {
			PromotionGroupsRelGoods row =
					promotionGroupsRelGoodsMapper.selectOne(
							new LambdaQueryWrapper<PromotionGroupsRelGoods>()
									.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
									.eq(PromotionGroupsRelGoods::getGroupsActivityId, line.getSupplierId())
									.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
									.last("LIMIT 1"));
			if (row == null) {
				return false;
			}
			return redisBehind(
					readRedisValue("group_item_store:" + line.getSupplierId() + ":" + line.getItemId()),
					intVal(row.getActivityStore()) - intVal(row.getActivityStoreFrozen()));
		}
		if ("employee_purchase".equals(orderClass) || "normal_employee_purchase".equals(orderClass)) {
			if (line.getSupplierId() <= 0L) {
				return platformCacheBehind(companyId, line.getItemId(), 0L);
			}
			if (jdbcTemplate == null) {
				return false;
			}
			Integer book =
					jdbcTemplate.queryForObject(
							"SELECT activity_store FROM employee_purchase_activity_items "
									+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
							Integer.class,
							companyId,
							line.getSupplierId(),
							line.getItemId());
			Integer frozen =
					jdbcTemplate.queryForObject(
							"SELECT activity_store_frozen FROM employee_purchase_activity_items "
									+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
							Integer.class,
							companyId,
							line.getSupplierId(),
							line.getItemId());
			return redisBehind(
					readRedisHash(
							employeeActivityRedisKey(companyId, line.getSupplierId()),
							employeeActivityRedisField(line.getItemId())),
					intVal(book) - intVal(frozen));
		}
		String pool = line.getPoolType() == null ? "" : line.getPoolType().toUpperCase(Locale.ROOT);
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			boolean storeBehind =
					line.getDistributorId() > 0L && platformCacheBehind(companyId, line.getItemId(), line.getDistributorId());
			long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
			boolean warehouseBehind =
					supplierItemId > 0L
							? supplierCacheBehind(companyId, supplierItemId)
							: platformCacheBehind(companyId, line.getItemId(), 0L);
			return storeBehind || warehouseBehind;
		}
		if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
			return platformCacheBehind(companyId, line.getItemId(), line.getDistributorId());
		}
		if ("SUPPLIER".equals(pool)) {
			return supplierCacheBehind(companyId, resolveSupplierItemId(companyId, line));
		}
		return platformCacheBehind(companyId, line.getItemId(), 0L);
	}

	private void syncReleaseCache(long companyId, OrderResourceLine line) {
		String orderClass = line.getOrderClass() == null ? "" : line.getOrderClass().toLowerCase(Locale.ROOT);
		if ("pointsmall".equals(orderClass) || "POINTSMALL".equalsIgnoreCase(line.getPoolType())) {
			PointsmallItems row =
					pointsmallItemsMapper.selectOne(
							new LambdaQueryWrapper<PointsmallItems>()
									.eq(PointsmallItems::getCompanyId, companyId)
									.eq(PointsmallItems::getItemId, line.getItemId())
									.last("LIMIT 1"));
			if (row != null) {
				writeRedisValue(
						"pointsmall_item_store:" + line.getItemId(),
						Math.max(0, intVal(row.getStore()) - intVal(row.getStoreFrozen())));
			}
			return;
		}
		if ("seckill".equals(orderClass)) {
			SeckillRelGoods row =
					seckillRelGoodsMapper.selectOne(
							new LambdaQueryWrapper<SeckillRelGoods>()
									.eq(SeckillRelGoods::getCompanyId, companyId)
									.eq(SeckillRelGoods::getSeckillId, line.getSupplierId())
									.eq(SeckillRelGoods::getItemId, line.getItemId())
									.last("LIMIT 1"));
			if (row != null) {
				writeRedisHash(
						"seckillActivityItemStore:" + companyId + ":" + line.getSupplierId(),
						"store_" + line.getItemId(),
						Math.max(0, intVal(row.getActivityStore()) - intVal(row.getActivityStoreFrozen())));
			}
			return;
		}
		if ("groups".equals(orderClass)) {
			PromotionGroupsRelGoods row =
					promotionGroupsRelGoodsMapper.selectOne(
							new LambdaQueryWrapper<PromotionGroupsRelGoods>()
									.eq(PromotionGroupsRelGoods::getCompanyId, companyId)
									.eq(PromotionGroupsRelGoods::getGroupsActivityId, line.getSupplierId())
									.eq(PromotionGroupsRelGoods::getItemId, line.getItemId())
									.last("LIMIT 1"));
			if (row != null) {
				writeRedisValue(
						"group_item_store:" + line.getSupplierId() + ":" + line.getItemId(),
						Math.max(0, intVal(row.getActivityStore()) - intVal(row.getActivityStoreFrozen())));
			}
			return;
		}
		if ("employee_purchase".equals(orderClass) || "normal_employee_purchase".equals(orderClass)) {
			if (line.getSupplierId() <= 0L) {
				syncPlatformCache(companyId, line.getItemId(), 0L);
				return;
			}
			if (jdbcTemplate == null) {
				return;
			}
			Integer book =
					jdbcTemplate.queryForObject(
							"SELECT activity_store FROM employee_purchase_activity_items "
									+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
							Integer.class,
							companyId,
							line.getSupplierId(),
							line.getItemId());
			Integer frozen =
					jdbcTemplate.queryForObject(
							"SELECT activity_store_frozen FROM employee_purchase_activity_items "
									+ "WHERE company_id = ? AND activity_id = ? AND item_id = ? LIMIT 1",
							Integer.class,
							companyId,
							line.getSupplierId(),
							line.getItemId());
			writeRedisHash(
					employeeActivityRedisKey(companyId, line.getSupplierId()),
					employeeActivityRedisField(line.getItemId()),
					Math.max(0, intVal(book) - intVal(frozen)));
			return;
		}
		String pool = line.getPoolType() == null ? "" : line.getPoolType().toUpperCase(Locale.ROOT);
		if ("DUAL".equals(pool) || "MERGED".equals(pool)) {
			if (line.getDistributorId() > 0L) {
				syncPlatformCache(companyId, line.getItemId(), line.getDistributorId());
			}
			long supplierItemId = supplierItemIdOfPlatform(companyId, line.getItemId());
			if (supplierItemId > 0L) {
				syncSupplierCache(companyId, supplierItemId);
			} else {
				syncPlatformCache(companyId, line.getItemId(), 0L);
			}
			return;
		}
		if ("DISTRIBUTOR".equals(pool) || "SHOP".equals(pool)) {
			syncPlatformCache(companyId, line.getItemId(), line.getDistributorId());
			return;
		}
		if ("SUPPLIER".equals(pool)) {
			syncSupplierCache(companyId, resolveSupplierItemId(companyId, line));
			return;
		}
		syncPlatformCache(companyId, line.getItemId(), 0L);
	}

	private boolean platformCacheBehind(long companyId, long itemId, long distributorId) {
		int available;
		if (distributorId > 0L) {
			DistributorItems row = loadDistributorItems(companyId, distributorId, itemId);
			available = intVal(row.getStore()) - intVal(row.getStoreFrozen());
		} else {
			Items row = loadItems(companyId, itemId);
			available = intVal(row.getStore()) - intVal(row.getStoreFrozen());
		}
		String key = distributorId > 0L ? "item_store:" + distributorId + "_" + itemId : "item_store:" + itemId;
		return redisBehind(readRedisValue(key), available);
	}

	private boolean supplierCacheBehind(long companyId, long supplierItemId) {
		SupplierItems row = loadSupplierItems(companyId, supplierItemId);
		return redisBehind(
				readRedisValue("supplier_item_store:" + supplierItemId),
				intVal(row.getStore()) - intVal(row.getStoreFrozen()));
	}

	private void syncPlatformCache(long companyId, long itemId, long distributorId) {
		if (itemStoreService == null) {
			return;
		}
		if (distributorId > 0L) {
			DistributorItems row = loadDistributorItems(companyId, distributorId, itemId);
			itemStoreService.syncAvailableCache(
					itemId, intVal(row.getStore()), intVal(row.getStoreFrozen()), distributorId);
			return;
		}
		Items row = loadItems(companyId, itemId);
		itemStoreService.syncAvailableCache(itemId, intVal(row.getStore()), intVal(row.getStoreFrozen()), 0L);
	}

	private void syncSupplierCache(long companyId, long supplierItemId) {
		if (supplierItemStoreService == null) {
			return;
		}
		SupplierItems row = loadSupplierItems(companyId, supplierItemId);
		supplierItemStoreService.syncAvailableCache(
				supplierItemId, intVal(row.getStore()), intVal(row.getStoreFrozen()));
	}

	private static boolean redisBehind(Integer redisAvailable, int dbAvailable) {
		if (redisAvailable == null) {
			return dbAvailable > 0;
		}
		return redisAvailable < dbAvailable;
	}

	private Integer readRedisValue(String key) {
		if (companysRedisTemplate == null) {
			return null;
		}
		String raw = companysRedisTemplate.opsForValue().get(key);
		return parseRedisInt(raw);
	}

	private Integer readRedisHash(String key, String field) {
		if (companysRedisTemplate == null) {
			return null;
		}
		Object raw = companysRedisTemplate.opsForHash().get(key, field);
		return parseRedisInt(raw == null ? null : raw.toString());
	}

	private void writeRedisValue(String key, int available) {
		if (companysRedisTemplate == null) {
			return;
		}
		companysRedisTemplate.opsForValue().set(key, String.valueOf(available));
	}

	private void writeRedisHash(String key, String field, int available) {
		if (companysRedisTemplate == null) {
			return;
		}
		companysRedisTemplate.opsForHash().put(key, field, String.valueOf(available));
	}

	private static Integer parseRedisInt(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static final class PendingReleaseCache {
		private final List<Runnable> actions = new ArrayList<>();
		private boolean flushRegistered;
		private long companyId;
		private long orderId;
	}

	private void adjustPlatformRedis(long itemId, int delta, long distributorId) {
		if (itemStoreService == null || delta == 0) {
			return;
		}
		itemStoreService.adjustAvailableCache(itemId, delta, distributorId);
	}

	private void adjustSupplierRedis(long supplierItemId, int delta) {
		if (supplierItemStoreService == null || delta == 0) {
			return;
		}
		supplierItemStoreService.adjustAvailableCache(supplierItemId, delta);
	}

	private void adjustRedisCounter(String key, int delta) {
		if (companysRedisTemplate == null || delta == 0) {
			return;
		}
		Long newVal = companysRedisTemplate.opsForValue().increment(key, delta);
		if (newVal != null && newVal < 0L) {
			companysRedisTemplate.opsForValue().increment(key, -delta);
			throw new ResourceException("商品库存不足");
		}
	}

	private void adjustRedisHash(String key, String field, int delta) {
		if (companysRedisTemplate == null || delta == 0) {
			return;
		}
		Long newVal = companysRedisTemplate.opsForHash().increment(key, field, delta);
		if (newVal != null && newVal < 0L) {
			companysRedisTemplate.opsForHash().increment(key, field, -delta);
			throw new ResourceException("商品库存不足");
		}
	}

	private void adjustEmployeeActivityRedis(
			long companyId, long activityId, long itemId, int seedAvailableIfMissing, int delta) {
		if (companysRedisTemplate == null || delta == 0) {
			return;
		}
		String key = employeeActivityRedisKey(companyId, activityId);
		String field = employeeActivityRedisField(itemId);
		Object existing = companysRedisTemplate.opsForHash().get(key, field);
		if (existing == null || existing.toString().isBlank()) {
			companysRedisTemplate
					.opsForHash()
					.put(key, field, String.valueOf(Math.max(0, seedAvailableIfMissing)));
		}
		Long newVal = companysRedisTemplate.opsForHash().increment(key, field, delta);
		if (newVal != null && newVal < 0L) {
			companysRedisTemplate.opsForHash().increment(key, field, (long) -delta);
			throw new ResourceException("商品库存不足");
		}
	}

	private static String employeeActivityRedisKey(long companyId, long activityId) {
		return "employeePurchaseActivityItemStore:" + companyId + ":" + activityId;
	}

	private static String employeeActivityRedisField(long itemId) {
		return "store_" + itemId;
	}
}