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

package cn.shopex.ecshopx.goods.service.operatorcart;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartSkuLoadFacade;
import cn.shopex.ecshopx.common.operatorcart.dto.CouponCartItemScope;
import cn.shopex.ecshopx.common.operatorcart.dto.OperatorCartSkuRowDto;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.ItemsRelTags;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.service.distributor.DistributorSupplierPlatformCommercialPolicy;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class OperatorCartSkuLoadFacadeImpl implements OperatorCartSkuLoadFacade {

	private static final int MAX_TAG_IDS = 100;

	private final ItemsMapper itemsMapper;
	private final DistributorItemsMapper distributorItemsMapper;
	private final ItemsRelTagsRepository itemsRelTagsRepository;
	private final OperatorCartMemberPriceApplicator operatorCartMemberPriceApplicator;
	private final ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;

	public OperatorCartSkuLoadFacadeImpl(ItemsMapper itemsMapper, DistributorItemsMapper distributorItemsMapper,
			ItemsRelTagsRepository itemsRelTagsRepository,
			OperatorCartMemberPriceApplicator operatorCartMemberPriceApplicator,
			ItemLogisticsStoreEnricher itemLogisticsStoreEnricher) {
		this.itemsMapper = itemsMapper;
		this.distributorItemsMapper = distributorItemsMapper;
		this.itemsRelTagsRepository = itemsRelTagsRepository;
		this.operatorCartMemberPriceApplicator = operatorCartMemberPriceApplicator;
		this.itemLogisticsStoreEnricher = itemLogisticsStoreEnricher;
	}

	@Override
	public List<OperatorCartSkuRowDto> loadSkus(long companyId, long distributorId, long targetUserId, List<Long> itemIds) {
		if (itemIds == null || itemIds.isEmpty()) {
			return List.of();
		}
		LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
		w.eq(Items::getCompanyId, companyId).in(Items::getItemId, itemIds);
		List<Items> rows = itemsMapper.selectList(w);
		Map<Long, Items> byId = rows.stream().collect(Collectors.toMap(Items::getItemId, x -> x, (a, b) -> a));
		List<OperatorCartSkuRowDto> out = new ArrayList<>(itemIds.size());
		for (Long id : itemIds) {
			Items it = byId.get(id);
			if (it == null) {
				continue;
			}
			OperatorCartSkuRowDto dto = new OperatorCartSkuRowDto();
			dto.setItemId(id);
			long def = it.getDefaultItemId() != null && it.getDefaultItemId() > 0 ? it.getDefaultItemId() : id;
			dto.setDefaultItemId(def);
			dto.setItemName(it.getItemName());
			dto.setUnitPriceFen(it.getPrice() != null ? it.getPrice() : 0);
			int rawStore = it.getStore() != null ? it.getStore() : 0;
			dto.setStoreFrozen(it.getStoreFrozen() == null ? 0 : it.getStoreFrozen());
			// 店务 cartdatalist 先 load 再 replace：有门店时展示口径与加购一致，不合并 logistics
			if (distributorId > 0L) {
				dto.setStore(Math.max(0, rawStore));
				dto.setLogisticsStore(Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsStore(companyId, it)));
			} else {
				dto.setStore(itemLogisticsStoreEnricher.combineEffectiveStore(
						companyId, distributorId, rawStore, it));
			}
			dto.setSaleDisabled(false);
			dto.setItemCategory(it.getItemCategory());
			dto.setBrandId(it.getBrandId());
			String st = it.getSpecialType();
			dto.setSpecialType(st != null && !st.isBlank() ? st : "normal");
			dto.setGoodsType(it.getType());
			dto.setItemType(it.getItemType());
			dto.setItemApproveStatus(it.getApproveStatus());
			dto.setIsGift(it.getIsGift());
			dto.setMarketPriceFen(it.getMarketPrice());
			dto.setBrief(it.getBrief());
			dto.setPics(it.getPics());
			dto.setCrossborderTaxRate(it.getCrossborderTaxRate());
			dto.setTaxstrategyId(it.getTaxstrategyId());
			dto.setTaxationNum(it.getTaxationNum());
			dto.setOrigincountryId(it.getOrigincountryId());
			dto.setIsMedicine(it.getIsMedicine());
			dto.setIsPrescription(it.getIsPrescription());
			dto.setStartNum(it.getStartNum());
			dto.setGoodsId(it.getGoodsId());
			out.add(dto);
		}
		return out;
	}

	@Override
	public List<OperatorCartSkuRowDto> applyDistributorSkuReplace(long companyId, long distributorId, String productModel,
			List<OperatorCartSkuRowDto> rows) {
		if (rows == null || rows.isEmpty() || distributorId <= 0 || !"standard".equals(productModel)) {
			return rows;
		}
		List<Long> ids = rows.stream().map(OperatorCartSkuRowDto::getItemId).toList();
		LambdaQueryWrapper<DistributorItems> w = new LambdaQueryWrapper<>();
		w.eq(DistributorItems::getCompanyId, companyId).eq(DistributorItems::getDistributorId, distributorId).in(DistributorItems::getItemId, ids);
		List<DistributorItems> dist = distributorItemsMapper.selectList(w);
		Map<Long, DistributorItems> bySku = new HashMap<>();
		for (DistributorItems di : dist) {
			if (di.getItemId() != null) {
				bySku.put(di.getItemId(), di);
			}
		}
		LambdaQueryWrapper<Items> iw = new LambdaQueryWrapper<>();
		iw.eq(Items::getCompanyId, companyId).in(Items::getItemId, ids);
		Map<Long, Items> itemsById = itemsMapper.selectList(iw).stream()
				.filter(it -> it.getItemId() != null)
				.collect(Collectors.toMap(Items::getItemId, it -> it, (a, b) -> a));
		for (OperatorCartSkuRowDto r : rows) {
			Items it = itemsById.get(r.getItemId());
			if (it != null) {
				int wh = DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(it)
						? Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsStore(companyId, it))
						: it.getStore() != null ? Math.max(0, it.getStore()) : 0;
				r.setWarehouseStore(wh);
				boolean supplierSku = DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(it);
				r.setWarehouseStoreFrozen(supplierSku
						? Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsFrozen(companyId, it))
						: (it.getStoreFrozen() == null ? 0 : it.getStoreFrozen()));
				r.setLogisticsStore(Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsStore(companyId, it)));
			}
			DistributorItems di = bySku.get(r.getItemId());
			if (di != null && Boolean.FALSE.equals(di.getIsCanSale())) {
				r.setSaleDisabled(true);
			}
			if (di != null && di.getPrice() != null && di.getPrice() > 0) {
				r.setUnitPriceFen(di.getPrice().intValue());
			}
			if (di == null) {
				r.setStore(0);
				r.setDistributorStore(0);
				continue;
			}
			int shopStore = di.getStore() != null ? Math.max(0, di.getStore().intValue()) : 0;
			r.setDistributorStore(shopStore);
			r.setStoreFrozen(di.getStoreFrozen() == null ? 0 : di.getStoreFrozen().intValue());
			if (Boolean.FALSE.equals(di.getIsCanSale())) {
				r.setStore(0);
				continue;
			}
			r.setStore(shopStore);
		}
		return rows;
	}

	@Override
	public void applyMemberPrices(long companyId, long targetUserId, List<OperatorCartSkuRowDto> rows) {
		operatorCartMemberPriceApplicator.apply(companyId, targetUserId, rows);
	}

	@Override
	public List<Long> listTagIdsByItemIds(long companyId, Collection<Long> defaultItemIds) {
		if (defaultItemIds == null || defaultItemIds.isEmpty()) {
			return List.of();
		}
		List<ItemsRelTags> rels = itemsRelTagsRepository.getLists(companyId, defaultItemIds);
		Set<Long> tagIds = new LinkedHashSet<>();
		for (ItemsRelTags rt : rels) {
			if (rt.getTagId() != null) {
				tagIds.add(rt.getTagId());
			}
		}
		List<Long> list = new ArrayList<>(tagIds);
		if (list.size() > MAX_TAG_IDS) {
			return list.subList(0, MAX_TAG_IDS);
		}
		return list;
	}

	@Override
	public Map<Long, CouponCartItemScope> loadCouponCartItemScopes(long companyId, Collection<Long> cartItemIds) {
		if (cartItemIds == null || cartItemIds.isEmpty()) {
			return Map.of();
		}
		List<Long> ids = new ArrayList<>(new LinkedHashSet<>(cartItemIds));
		LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
		w.eq(Items::getCompanyId, companyId).in(Items::getItemId, ids);
		List<Items> rows = itemsMapper.selectList(w);
		Map<Long, Items> byId = new HashMap<>();
		if (rows != null) {
			for (Items it : rows) {
				if (it.getItemId() != null) {
					byId.put(it.getItemId(), it);
				}
			}
		}
		Set<Long> tagLookupIds = new LinkedHashSet<>();
		for (Long id : ids) {
			if (id == null || id <= 0L) {
				continue;
			}
			tagLookupIds.add(id);
			Items it = byId.get(id);
			if (it != null) {
				long def = it.getDefaultItemId() != null && it.getDefaultItemId() > 0 ? it.getDefaultItemId() : id;
				tagLookupIds.add(def);
			}
		}
		Map<Long, Set<Long>> tagsByGoodsId = new HashMap<>();
		if (!tagLookupIds.isEmpty()) {
			List<ItemsRelTags> rels = itemsRelTagsRepository.getLists(companyId, tagLookupIds);
			if (rels != null) {
				for (ItemsRelTags rt : rels) {
					if (rt.getItemId() == null || rt.getTagId() == null) {
						continue;
					}
					tagsByGoodsId.computeIfAbsent(rt.getItemId(), k -> new LinkedHashSet<>()).add(rt.getTagId());
				}
			}
		}
		Map<Long, CouponCartItemScope> out = new LinkedHashMap<>();
		for (Long id : ids) {
			if (id == null || id <= 0L) {
				continue;
			}
			Items it = byId.get(id);
			long def = id;
			Long categoryId = null;
			Integer brandId = null;
			if (it != null) {
				def = it.getDefaultItemId() != null && it.getDefaultItemId() > 0 ? it.getDefaultItemId() : id;
				categoryId = parseCategoryId(it.getItemCategory());
				if (it.getBrandId() != null && it.getBrandId() > 0) {
					brandId = it.getBrandId();
				}
			}
			Set<Long> tags = new LinkedHashSet<>();
			Set<Long> skuTags = tagsByGoodsId.get(id);
			if (skuTags != null) {
				tags.addAll(skuTags);
			}
			if (def != id) {
				Set<Long> spuTags = tagsByGoodsId.get(def);
				if (spuTags != null) {
					tags.addAll(spuTags);
				}
			}
			out.put(id, new CouponCartItemScope(id, def, categoryId, brandId, tags));
		}
		return out;
	}

	private static Long parseCategoryId(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		try {
			long v = Long.parseLong(raw.trim());
			return v > 0L ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Override
	public void fillCouponGoodsFilterLists(long companyId, List<Long> cartItemIds, Map<String, Object> filter) {
		if (cartItemIds == null || cartItemIds.isEmpty() || filter == null) {
			return;
		}
		if (hasCompleteGoodsScopeKeys(filter)) {
			return;
		}
		LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
		w.eq(Items::getCompanyId, companyId).in(Items::getItemId, cartItemIds);
		List<Items> rows = itemsMapper.selectList(w);
		List<Long> defaultIds = new ArrayList<>();
		List<Long> mainCats = new ArrayList<>();
		List<Integer> brands = new ArrayList<>();
		for (Items it : rows) {
			long def = it.getDefaultItemId() != null && it.getDefaultItemId() > 0 ? it.getDefaultItemId() : it.getItemId();
			defaultIds.add(def);
			String cat = it.getItemCategory();
			if (cat != null && !cat.isBlank()) {
				try {
					mainCats.add(Long.parseLong(cat.trim()));
				} catch (NumberFormatException ignored) {
				}
			}
			if (it.getBrandId() != null && it.getBrandId() > 0) {
				brands.add(it.getBrandId());
			}
		}
		filter.put("default_item_id", distinctLong(defaultIds));
		filter.put("item_main_cat_id", distinctLong(mainCats));
		filter.put("brand_id", distinctInt(brands));
	}

	private static List<Long> distinctLong(List<Long> in) {
		return new ArrayList<>(new LinkedHashSet<>(in.stream().filter(Objects::nonNull).toList()));
	}

	private static List<Integer> distinctInt(List<Integer> in) {
		return new ArrayList<>(new LinkedHashSet<>(in.stream().filter(Objects::nonNull).toList()));
	}

	@Override
	public OperatorCartSkuRowDto resolveSkuForOperatorCartAdd(long companyId, long distributorId, long itemId,
			String productModel) {
		LambdaQueryWrapper<Items> w = new LambdaQueryWrapper<>();
		w.eq(Items::getCompanyId, companyId).eq(Items::getItemId, itemId);
		Items it = itemsMapper.selectOne(w);
		if (it == null) {
			throw new ResourceException("商品不存在");
		}
		OperatorCartSkuRowDto dto = new OperatorCartSkuRowDto();
		dto.setItemId(itemId);
		long def = it.getDefaultItemId() != null && it.getDefaultItemId() > 0 ? it.getDefaultItemId() : itemId;
		dto.setDefaultItemId(def);
		dto.setItemName(it.getItemName());
		dto.setUnitPriceFen(it.getPrice() != null ? it.getPrice() : 0);
		int localStore = it.getStore() != null ? it.getStore() : 0;
		dto.setStoreFrozen(it.getStoreFrozen() == null ? 0 : it.getStoreFrozen());
		String st = it.getSpecialType();
		dto.setSpecialType(st != null && !st.isBlank() ? st : "normal");
		dto.setSaleDisabled(false);
		dto.setItemCategory(it.getItemCategory());
		dto.setBrandId(it.getBrandId());
		dto.setLogisticsStore(Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsStore(companyId, it)));
		dto.setWarehouseStoreFrozen(
				Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsFrozen(companyId, it)));

		if (distributorId == 0L || (productModel != null && "platform".equalsIgnoreCase(productModel))) {
			// platform 店务：库存 SSOT=items，不落 is_total_store 语义
			dto.setIsTotalStore(null);
			dto.setStore(itemLogisticsStoreEnricher.combineEffectiveStore(
					companyId, distributorId, localStore, it));
			return dto;
		}

		if (productModel != null && "standard".equalsIgnoreCase(productModel)) {
			dto.setIsTotalStore(null);
			boolean supplierSku = DistributorSupplierPlatformCommercialPolicy.isSupplierPlatformSku(it);
			dto.setWarehouseStore(supplierSku
					? Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsStore(companyId, it))
					: Math.max(0, localStore));
			dto.setWarehouseStoreFrozen(supplierSku
					? Math.max(0, itemLogisticsStoreEnricher.resolveLogisticsFrozen(companyId, it))
					: (it.getStoreFrozen() == null ? 0 : it.getStoreFrozen()));
			LambdaQueryWrapper<DistributorItems> dw = new LambdaQueryWrapper<>();
			dw.eq(DistributorItems::getCompanyId, companyId).eq(DistributorItems::getDistributorId, distributorId)
					.eq(DistributorItems::getItemId, itemId);
			DistributorItems di = distributorItemsMapper.selectOne(dw);
			if (di != null) {
				if (di.getPrice() != null && di.getPrice() > 0) {
					long p = di.getPrice();
					dto.setUnitPriceFen(p > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) p);
				}
				int shopStore = di.getStore() != null ? Math.max(0, di.getStore().intValue()) : 0;
				dto.setDistributorStore(shopStore);
				dto.setStoreFrozen(di.getStoreFrozen() == null ? 0 : di.getStoreFrozen().intValue());
				if (Boolean.FALSE.equals(di.getIsCanSale())) {
					dto.setStore(0);
					return dto;
				}
				dto.setStore(shopStore);
				return dto;
			}
			dto.setStore(0);
			dto.setDistributorStore(0);
			return dto;
		}

		LambdaQueryWrapper<DistributorItems> dw = new LambdaQueryWrapper<>();
		dw.eq(DistributorItems::getCompanyId, companyId).eq(DistributorItems::getDistributorId, distributorId)
				.eq(DistributorItems::getItemId, itemId);
		DistributorItems di = distributorItemsMapper.selectOne(dw);
		if (di != null) {
			boolean totalStore = Boolean.TRUE.equals(di.getIsTotalStore());
			dto.setIsTotalStore(totalStore);
			// 门店访问一律读门店销售价；库存仍仅在 is_total_store=false 时覆盖
			if (di.getPrice() != null && di.getPrice() > 0) {
				long p = di.getPrice();
				dto.setUnitPriceFen(p > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) p);
			}
			if (!totalStore) {
				if (di.getStore() != null) {
					long s = di.getStore();
					if (s > Integer.MAX_VALUE) {
						localStore = Integer.MAX_VALUE;
					} else {
						localStore = (int) s;
					}
				}
				dto.setDistributorStore(localStore);
				dto.setStoreFrozen(di.getStoreFrozen() == null ? 0 : di.getStoreFrozen().intValue());
			}
			if (Boolean.FALSE.equals(di.getIsCanSale())) {
				dto.setStore(0);
				return dto;
			}
			dto.setStore(itemLogisticsStoreEnricher.combineEffectiveStore(
					companyId, distributorId, localStore, it));
			return dto;
		}

		Integer itemDistId = it.getDistributorId();
		if (itemDistId != null && itemDistId > 0) {
			if (itemDistId.longValue() == distributorId) {
				dto.setIsTotalStore(Boolean.TRUE);
				dto.setStore(itemLogisticsStoreEnricher.combineEffectiveStore(
						companyId, distributorId, localStore, it));
				return dto;
			}
			throw new ResourceException("无效商品");
		}
		throw new ResourceException("无效商品");
	}
}
