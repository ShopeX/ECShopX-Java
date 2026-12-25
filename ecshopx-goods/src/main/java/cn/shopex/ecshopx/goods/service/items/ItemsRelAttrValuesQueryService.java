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

package cn.shopex.ecshopx.goods.service.items;

import cn.shopex.ecshopx.goods.domain.ItemRelAttributes;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeCategories;
import cn.shopex.ecshopx.goods.domain.ItemsAttributes;
import cn.shopex.ecshopx.goods.domain.ItemsAttributeValues;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeCategoriesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributeValuesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.goods.service.ItemsAttributesMultiLangApplier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 批量解析 {@code items_rel_attributes} 与属性主档/属性值，产出详情页规格与参数结构。
 */
@Service
public class ItemsRelAttrValuesQueryService {

	private final ItemsAttributesRepository itemsAttributesRepository;
	private final ItemsAttributeValuesRepository itemsAttributeValuesRepository;
	private final ItemsAttributeCategoriesRepository categoriesRepository;
	private final ItemsAttributesMultiLangApplier itemsAttributesMultiLangApplier;

	public ItemsRelAttrValuesQueryService(ItemsAttributesRepository itemsAttributesRepository,
			ItemsAttributeValuesRepository itemsAttributeValuesRepository) {
		this(itemsAttributesRepository, itemsAttributeValuesRepository, null, null);
	}

	@Autowired
	public ItemsRelAttrValuesQueryService(ItemsAttributesRepository itemsAttributesRepository,
			ItemsAttributeValuesRepository itemsAttributeValuesRepository,
			@Autowired(required = false) ItemsAttributeCategoriesRepository categoriesRepository,
			@Autowired(required = false) ItemsAttributesMultiLangApplier itemsAttributesMultiLangApplier) {
		this.itemsAttributesRepository = itemsAttributesRepository;
		this.itemsAttributeValuesRepository = itemsAttributeValuesRepository;
		this.categoriesRepository = categoriesRepository;
		this.itemsAttributesMultiLangApplier = itemsAttributesMultiLangApplier;
	}

	public ItemDetailAttrData assemble(long companyId, List<ItemRelAttributes> relRows) {
		return assemble(companyId, relRows, null);
	}

	public ItemDetailAttrData assemble(long companyId, List<ItemRelAttributes> relRows, String countryCode) {
		ItemDetailAttrData out = new ItemDetailAttrData();
		if (relRows == null || relRows.isEmpty()) {
			return out;
		}

		Set<Long> attributeValueIds = new LinkedHashSet<>();
		Set<Long> attributeIds = new LinkedHashSet<>();
		Map<String, String> customByItemValueKey = new HashMap<>();
		Map<String, List<String>> imageByItemValueKey = new HashMap<>();

		for (ItemRelAttributes row : relRows) {
			Long av = row.getAttributeValueId();
			if (av != null && av > 0) {
				attributeValueIds.add(av);
				String key = row.getItemId() + "_" + av;
				List<String> parsedImages = parseRelImageUrls(row.getImageUrl());
				if (!imageByItemValueKey.containsKey(key) || imageByItemValueKey.get(key).isEmpty()) {
					imageByItemValueKey.put(key, parsedImages);
				}
				customByItemValueKey.put(key, row.getCustomAttributeValue());
				out.attrValuesCustom.put(av, row.getCustomAttributeValue());
			}
			if (row.getAttributeId() != null && row.getAttributeId() > 0) {
				attributeIds.add(row.getAttributeId());
			}
		}

		Map<Long, ItemsAttributes> attrById = itemsAttributesRepository.listByCompanyAndAttributeIdsIn(companyId, attributeIds).stream()
				.collect(Collectors.toMap(ItemsAttributes::getAttributeId, a -> a, (a, b) -> a, LinkedHashMap::new));

		Map<Long, String> categoryNameById = loadCategoryNames(companyId, attrById);

		Map<Long, ItemsAttributeValues> valById = new HashMap<>();
		if (!attributeValueIds.isEmpty()) {
			for (ItemsAttributeValues v : itemsAttributeValuesRepository.listByCompanyAndAttributeValueIdsIn(companyId, attributeValueIds)) {
				valById.put(v.getAttributeValueId(), v);
			}
		}

		Map<Long, String> attrNameOverlay = loadAttrNameOverlay(companyId, countryCode, attrById);
		Map<Long, String> valNameOverlay = loadValNameOverlay(companyId, countryCode, valById);

		Map<Long, ItemSpecDescBuilder> specDescBuilders = new LinkedHashMap<>();

		for (ItemRelAttributes row : relRows) {
			String at = row.getAttributeType();
			long aid = row.getAttributeId() != null ? row.getAttributeId() : 0L;
			ItemsAttributes attrDef = attrById.get(aid);
			String attrName = attrNameOverlay.getOrDefault(
					aid, attrDef != null && attrDef.getAttributeName() != null ? attrDef.getAttributeName() : "");
			if ("brand".equals(at)) {
				out.brand.put("brand_id", aid);
				out.brand.put("goods_brand", attrName);
				out.brand.put("brand_logo", row.getImageUrl() != null ? row.getImageUrl() : "");
			} else if (aid > 0 && !out.attributeIds.contains(aid)) {
				out.attributeIds.add(aid);
			}

			long avId = row.getAttributeValueId() != null ? row.getAttributeValueId() : 0L;
			String ivKey = row.getItemId() + "_" + avId;
			ItemsAttributeValues valRow = avId > 0 ? valById.get(avId) : null;
			String customName = avId > 0 ? customByItemValueKey.get(ivKey) : row.getCustomAttributeValue();
			String baseValName = valNameOverlay.getOrDefault(
					avId, valRow != null && valRow.getAttributeValue() != null ? valRow.getAttributeValue() : "");
			String displayValName = StringUtils.hasText(customName) ? customName : baseValName;
			List<String> itemImgList = imageByItemValueKey.getOrDefault(ivKey, List.of());
			String specImg = valRow != null && valRow.getImageUrl() != null ? valRow.getImageUrl() : "";
			if (!itemImgList.isEmpty()) {
				specImg = itemImgList.get(0);
			}

			String rowCustom = row.getCustomAttributeValue();
			if ("item_params".equals(at) && aid > 0 && (avId > 0 || StringUtils.hasText(rowCustom))) {
				String paramValName = StringUtils.hasText(rowCustom) ? rowCustom.trim() : baseValName;
				Long catId = attrDef != null && attrDef.getAttributeCategoryId() != null && attrDef.getAttributeCategoryId() > 0
						? attrDef.getAttributeCategoryId()
						: null;
				Map<String, Object> pm = new LinkedHashMap<>();
				pm.put("attribute_id", aid);
				pm.put("attribute_name", attrName);
				pm.put("attribute_category_id", catId);
				pm.put("attribute_category_name", catId != null ? categoryNameById.get(catId) : null);
				pm.put("attribute_value_id", avId > 0 ? avId : null);
				pm.put("attribute_value_name", paramValName);
				out.itemParams.add(pm);
			}

			if ("item_spec".equals(at)) {
				ItemsAttributes specAttrEff = attrDef;
				if (specAttrEff == null) {
					specAttrEff = new ItemsAttributes();
					specAttrEff.setAttributeName("-");
					specAttrEff.setIsImage("false");
				}
				final ItemsAttributes specAttr = specAttrEff;
				ItemSpecDescBuilder sb = specDescBuilders.computeIfAbsent(aid, k -> new ItemSpecDescBuilder(aid, specAttr));
				Map<String, Object> sv = new LinkedHashMap<>();
				sv.put("spec_value_id", avId);
				sv.put("spec_custom_value_name", StringUtils.hasText(customName) ? customName : null);
				sv.put("spec_value_name", displayValName);
				sv.put("item_image_url", itemImgList);
				sv.put("spec_image_url", specImg);
				sb.specValues.put(avId, sv);

				long iid = row.getItemId() != null ? row.getItemId() : 0L;
				Map<String, Object> ispec = new LinkedHashMap<>();
				ispec.put("item_id", iid);
				ispec.put("spec_id", aid);
				ispec.put("spec_value_id", avId);
				ispec.put("spec_name", specAttr.getAttributeName() != null ? specAttr.getAttributeName() : "");
				ispec.put("spec_custom_value_name", StringUtils.hasText(customName) ? customName : null);
				ispec.put("spec_value_name", displayValName);
				ispec.put("item_image_url", itemImgList);
				ispec.put("spec_image_url", specImg);
				out.itemSpecNested.computeIfAbsent(iid, k -> new LinkedHashMap<>()).put(aid, ispec);
			}
		}

		for (ItemSpecDescBuilder sb : specDescBuilders.values()) {
			Map<String, Object> desc = new LinkedHashMap<>();
			desc.put("spec_id", sb.specId);
			desc.put("spec_name", sb.attr.getAttributeName() != null ? sb.attr.getAttributeName() : "");
			boolean isImage = "true".equalsIgnoreCase(String.valueOf(sb.attr.getIsImage()));
			desc.put("is_image", isImage);
			List<Map<String, Object>> vals = new ArrayList<>(sb.specValues.values());
			vals.sort(Comparator.comparing(m -> Objects.toString(m.get("spec_value_id"), "")));
			desc.put("spec_values", vals);
			out.itemSpecDesc.add(desc);
			if (isImage) {
				out.specImages = vals;
			}
		}

		return out;
	}

	private Map<Long, String> loadCategoryNames(long companyId, Map<Long, ItemsAttributes> attrById) {
		if (categoriesRepository == null || attrById.isEmpty()) {
			return Map.of();
		}
		Set<Long> categoryIds = new LinkedHashSet<>();
		for (ItemsAttributes attr : attrById.values()) {
			if ("item_params".equals(attr.getAttributeType())
					&& attr.getAttributeCategoryId() != null
					&& attr.getAttributeCategoryId() > 0) {
				categoryIds.add(attr.getAttributeCategoryId());
			}
		}
		if (categoryIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, String> nameById = new HashMap<>();
		for (ItemsAttributeCategories c : categoriesRepository.listByCompanyAndIds(companyId, categoryIds)) {
			nameById.put(c.getAttributeCategoryId(), c.getCategoryName());
		}
		return nameById;
	}

	private Map<Long, String> loadAttrNameOverlay(
			long companyId, String countryCode, Map<Long, ItemsAttributes> attrById) {
		if (itemsAttributesMultiLangApplier == null || !StringUtils.hasText(countryCode) || attrById.isEmpty()) {
			return Map.of();
		}
		List<Map<String, Object>> rows = new ArrayList<>(attrById.size());
		for (ItemsAttributes a : attrById.values()) {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("attribute_id", a.getAttributeId());
			m.put("attribute_name", a.getAttributeName());
			rows.add(m);
		}
		itemsAttributesMultiLangApplier.applyListLangForAttributes(companyId, countryCode, rows);
		Map<Long, String> out = new HashMap<>();
		for (Map<String, Object> m : rows) {
			Object id = m.get("attribute_id");
			Object name = m.get("attribute_name");
			if (id instanceof Number n && name != null) {
				out.put(n.longValue(), name.toString());
			}
		}
		return out;
	}

	private Map<Long, String> loadValNameOverlay(
			long companyId, String countryCode, Map<Long, ItemsAttributeValues> valById) {
		if (itemsAttributesMultiLangApplier == null || !StringUtils.hasText(countryCode) || valById.isEmpty()) {
			return Map.of();
		}
		List<Map<String, Object>> rows = new ArrayList<>(valById.size());
		for (ItemsAttributeValues v : valById.values()) {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("attribute_value_id", v.getAttributeValueId());
			m.put("attribute_value", v.getAttributeValue());
			rows.add(m);
		}
		itemsAttributesMultiLangApplier.applyListLangForAttributeValues(companyId, countryCode, rows);
		Map<Long, String> out = new HashMap<>();
		for (Map<String, Object> m : rows) {
			Object id = m.get("attribute_value_id");
			Object val = m.get("attribute_value");
			if (id instanceof Number n && val != null) {
				out.put(n.longValue(), val.toString());
			}
		}
		return out;
	}

	private static List<String> parseRelImageUrls(String imageUrl) {
		Object resolved = GoodsItemsListRowMapper.resolvePicsForListRow(imageUrl);
		if (resolved instanceof List<?> list) {
			List<String> out = new ArrayList<>();
			for (Object o : list) {
				if (o != null) {
					String s = o.toString();
					if (StringUtils.hasText(s)) {
						out.add(s);
					}
				}
			}
			return out;
		}
		if (resolved instanceof String s && StringUtils.hasText(s)) {
			return List.of(s);
		}
		return List.of();
	}

	private static final class ItemSpecDescBuilder {
		final long specId;
		final ItemsAttributes attr;
		final Map<Long, Map<String, Object>> specValues = new LinkedHashMap<>();

		ItemSpecDescBuilder(long specId, ItemsAttributes attr) {
			this.specId = specId;
			this.attr = attr;
		}
	}

	public static final class ItemDetailAttrData {
		public final List<Long> attributeIds = new ArrayList<>();
		public final Map<Long, String> attrValuesCustom = new LinkedHashMap<>();
		public final Map<String, Object> brand = new LinkedHashMap<>();
		public final List<Map<String, Object>> itemParams = new ArrayList<>();
		public final List<Map<String, Object>> itemSpecDesc = new ArrayList<>();
		public List<Map<String, Object>> specImages = List.of();
		/** itemId -> (specAttributeId -> spec row map) */
		public final Map<Long, Map<Long, Map<String, Object>>> itemSpecNested = new LinkedHashMap<>();
	}
}
