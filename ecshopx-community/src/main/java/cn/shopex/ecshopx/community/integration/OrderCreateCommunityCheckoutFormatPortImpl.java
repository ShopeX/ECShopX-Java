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

package cn.shopex.ecshopx.community.integration;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreateCommunityCheckoutFormatPort;
import cn.shopex.ecshopx.community.domain.CommunityActivity;
import cn.shopex.ecshopx.community.domain.CommunityActivityItem;
import cn.shopex.ecshopx.community.mapper.CommunityActivityItemMapper;
import cn.shopex.ecshopx.community.mapper.CommunityActivityMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OrderCreateCommunityCheckoutFormatPortImpl implements OrderCreateCommunityCheckoutFormatPort {

	private static final String MSG_ACTIVITY_REQUIRED = "团购活动无效";
	private static final String MSG_ITEM_INVALID = "购买商品无效，请重新结算";

	private final CommunityActivityMapper communityActivityMapper;
	private final CommunityActivityItemMapper communityActivityItemMapper;
	private final ObjectMapper objectMapper;

	public OrderCreateCommunityCheckoutFormatPortImpl(
			CommunityActivityMapper communityActivityMapper,
			CommunityActivityItemMapper communityActivityItemMapper,
			ObjectMapper objectMapper) {
		this.communityActivityMapper = communityActivityMapper;
		this.communityActivityItemMapper = communityActivityItemMapper;
		this.objectMapper = objectMapper;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void applyCommunityCheckoutFormat(NormalOrderCreateParams p, boolean isCheck) {
		Map<String, Object> pr = p.getParams();
		if (!"normal_community".equals(stringVal(pr.get("order_type")))) {
			return;
		}
		long companyId = longVal(pr.get("company_id"), 0L);
		long activityId = resolveCommunityActivityId(pr);
		if (companyId <= 0L || activityId <= 0L) {
			if (isCheck) {
				throw new ResourceException(MSG_ACTIVITY_REQUIRED);
			}
			return;
		}

		CommunityActivity activity = communityActivityMapper.selectById(activityId);
		if (activity == null || activity.getCompanyId() == null || activity.getCompanyId() != companyId) {
			if (isCheck) {
				throw new ResourceException(MSG_ACTIVITY_REQUIRED);
			}
			return;
		}

		Map<String, Object> od = p.getOrderData();
		Object itemsRaw = od.get("items");
		if (!(itemsRaw instanceof List<?> rawList) || rawList.isEmpty()) {
			return;
		}

		List<Long> itemIds = new ArrayList<>();
		for (Object o : rawList) {
			if (!(o instanceof Map<?, ?> row)) {
				continue;
			}
			long itemId = longVal(((Map<String, Object>) row).get("item_id"), 0L);
			if (itemId > 0L) {
				itemIds.add(itemId);
			}
		}
		if (itemIds.isEmpty()) {
			return;
		}

		List<CommunityActivityItem> activityItemRows =
				communityActivityItemMapper.selectList(
						Wrappers.<CommunityActivityItem>lambdaQuery()
								.eq(CommunityActivityItem::getActivityId, activityId)
								.in(CommunityActivityItem::getItemId, itemIds));
		Map<Long, CommunityActivityItem> byItemId = new LinkedHashMap<>();
		for (CommunityActivityItem row : activityItemRows) {
			if (row.getItemId() != null) {
				byItemId.put(row.getItemId(), row);
			}
		}

		long sumItemFee = 0L;
		int totalItemNum = 0;
		String firstItemName = "";
		for (Object o : rawList) {
			if (!(o instanceof Map<?, ?> rawMap)) {
				continue;
			}
			Map<String, Object> line = (Map<String, Object>) rawMap;
			long itemId = longVal(line.get("item_id"), 0L);
			CommunityActivityItem snap = byItemId.get(itemId);
			if (snap == null) {
				if (isCheck) {
					throw new ResourceException(MSG_ITEM_INVALID);
				}
				continue;
			}
			int num = (int) Math.min(Math.max(1L, longVal(line.get("num"), 1L)), Integer.MAX_VALUE);
			totalItemNum += num;
			Integer store = snap.getStore();
			if (store != null && num > store) {
				throw new ResourceException("商品库存不足");
			}
			int unitPrice = snap.getPrice() == null ? 0 : snap.getPrice();
			int linePay = unitPrice * num;
			line.put("price", unitPrice);
			line.put("item_name", stringVal(snap.getItemName()));
			line.put("goods_id", snap.getGoodsId() != null ? snap.getGoodsId() : itemId);
			if (snap.getMarketPrice() != null) {
				line.put("market_price", snap.getMarketPrice());
			}
			if (snap.getCostPrice() != null) {
				line.put("cost_price", snap.getCostPrice());
			}
			if (StringUtils.hasText(snap.getItemSpecDesc())) {
				line.put("item_spec_desc", snap.getItemSpecDesc());
			}
			String pic = resolveDisplayPic(snap.getItemPics());
			if (StringUtils.hasText(pic)) {
				line.put("pic", pic);
			}
			line.put("item_fee", linePay);
			line.put("total_fee", linePay);
			line.put("discount_fee", 0);
			sumItemFee += linePay;
			if (!StringUtils.hasText(firstItemName) && StringUtils.hasText(snap.getItemName())) {
				firstItemName = snap.getItemName().trim();
			}
		}

		od.put("item_fee", String.valueOf(sumItemFee));
		od.put("total_fee", sumItemFee);
		od.put("market_fee", String.valueOf(sumItemFee));
		if (totalItemNum > 0) {
			od.put("totalItemNum", totalItemNum);
		}
		if (StringUtils.hasText(firstItemName)) {
			String title = firstItemName;
			if (rawList.size() > 1) {
				title = title + "等" + rawList.size() + "件商品";
			}
			od.put("title", title);
		}
		pr.put("community_activity_id", activityId);
		od.put("community_activity_id", activityId);
	}

	private long resolveCommunityActivityId(Map<String, Object> pr) {
		long id = longVal(pr.get("community_activity_id"), 0L);
		if (id > 0L) {
			return id;
		}
		return longVal(pr.get("activity_id"), 0L);
	}

	private String resolveDisplayPic(String itemPicsRaw) {
		if (!StringUtils.hasText(itemPicsRaw)) {
			return "";
		}
		String trimmed = itemPicsRaw.trim();
		try {
			Object parsed = objectMapper.readValue(trimmed, Object.class);
			return firstPicFromParsed(parsed);
		} catch (Exception ignored) {
			return trimmed;
		}
	}

	@SuppressWarnings("unchecked")
	private static String firstPicFromParsed(Object parsed) {
		if (parsed == null) {
			return "";
		}
		if (parsed instanceof String s) {
			return s.trim();
		}
		if (parsed instanceof List<?> list) {
			for (Object el : list) {
				String pic = firstPicFromParsed(el);
				if (StringUtils.hasText(pic)) {
					return pic;
				}
			}
			return "";
		}
		if (parsed instanceof Map<?, ?> map) {
			for (String key : new String[] {"url", "pic", "img", "image"}) {
				Object v = map.get(key);
				if (v != null && StringUtils.hasText(v.toString())) {
					return v.toString().trim();
				}
			}
		}
		return "";
	}

	private static long longVal(Object v, long def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static String stringVal(Object v) {
		return v == null ? "" : v.toString().trim();
	}
}