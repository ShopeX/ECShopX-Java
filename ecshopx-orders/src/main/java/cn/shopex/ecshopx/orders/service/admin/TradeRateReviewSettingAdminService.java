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

package cn.shopex.ecshopx.orders.service.admin;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewSetting;
import cn.shopex.ecshopx.orders.mapper.TradeRateReviewSettingMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 管理端评价审核设置：读取默认值、保存开关与低星阈值。 */
@Service
public class TradeRateReviewSettingAdminService {

	static final int DEFAULT_THRESHOLD = 2;

	private final TradeRateReviewSettingMapper settingMapper;

	public TradeRateReviewSettingAdminService(TradeRateReviewSettingMapper settingMapper) {
		this.settingMapper = settingMapper;
	}

	public Map<String, Object> get(long companyId) {
		TradeRateReviewSetting row = settingMapper.selectById(companyId);
		if (row == null) {
			return defaults();
		}
		return toRow(row);
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> save(long companyId, Map<String, Object> body) {
		boolean global = requireBoolean(body, "global_review_enabled");
		boolean reject = requireBoolean(body, "reject_enabled");
		boolean sensitive = requireBoolean(body, "sensitive_enabled");
		boolean lowStar = requireBoolean(body, "low_star_enabled");
		int threshold = requireThreshold(body == null ? null : body.get("low_star_threshold"));
		boolean image = requireBoolean(body, "image_enabled");

		int now = now();
		TradeRateReviewSetting existing = settingMapper.selectById(companyId);
		if (existing == null) {
			TradeRateReviewSetting row = new TradeRateReviewSetting();
			row.setCompanyId(companyId);
			fill(row, global, reject, sensitive, lowStar, threshold, image);
			row.setCreated(now);
			row.setUpdated(now);
			settingMapper.insert(row);
		} else {
			fill(existing, global, reject, sensitive, lowStar, threshold, image);
			existing.setUpdated(now);
			settingMapper.updateById(existing);
		}
		return get(companyId);
	}

	private static void fill(
			TradeRateReviewSetting row,
			boolean global,
			boolean reject,
			boolean sensitive,
			boolean lowStar,
			int threshold,
			boolean image) {
		row.setGlobalReviewEnabled(global);
		row.setRejectEnabled(reject);
		row.setSensitiveEnabled(sensitive);
		row.setLowStarEnabled(lowStar);
		row.setLowStarThreshold(threshold);
		row.setImageEnabled(image);
	}

	private static Map<String, Object> defaults() {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("global_review_enabled", true);
		data.put("reject_enabled", true);
		data.put("sensitive_enabled", true);
		data.put("low_star_enabled", true);
		data.put("low_star_threshold", DEFAULT_THRESHOLD);
		data.put("image_enabled", true);
		data.put("updated", null);
		return data;
	}

	private static Map<String, Object> toRow(TradeRateReviewSetting row) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("global_review_enabled", Boolean.TRUE.equals(row.getGlobalReviewEnabled()));
		data.put("reject_enabled", Boolean.TRUE.equals(row.getRejectEnabled()));
		data.put("sensitive_enabled", Boolean.TRUE.equals(row.getSensitiveEnabled()));
		data.put("low_star_enabled", Boolean.TRUE.equals(row.getLowStarEnabled()));
		data.put(
				"low_star_threshold",
				row.getLowStarThreshold() == null ? DEFAULT_THRESHOLD : row.getLowStarThreshold());
		data.put("image_enabled", Boolean.TRUE.equals(row.getImageEnabled()));
		data.put("updated", row.getUpdated());
		return data;
	}

	private static boolean requireBoolean(Map<String, Object> body, String key) {
		if (body == null || !body.containsKey(key) || body.get(key) == null) {
			throw new BadRequestException("审核设置参数无效");
		}
		Object raw = body.get(key);
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			int v = n.intValue();
			if (n.doubleValue() == v && (v == 0 || v == 1)) {
				return v == 1;
			}
			throw new BadRequestException("审核设置参数无效");
		}
		String text = String.valueOf(raw).trim();
		if ("true".equalsIgnoreCase(text) || "1".equals(text)) {
			return true;
		}
		if ("false".equalsIgnoreCase(text) || "0".equals(text)) {
			return false;
		}
		throw new BadRequestException("审核设置参数无效");
	}

	private static int requireThreshold(Object raw) {
		if (raw == null) {
			throw new BadRequestException("低星阈值无效");
		}
		Integer parsed = parseInt(raw);
		if (parsed == null || parsed < 1 || parsed > 5) {
			throw new BadRequestException("低星阈值无效");
		}
		return parsed;
	}

	private static Integer parseInt(Object raw) {
		if (raw instanceof Integer i) {
			return i;
		}
		if (raw instanceof Number n) {
			double d = n.doubleValue();
			int v = n.intValue();
			if (d != v) {
				return null;
			}
			return v;
		}
		try {
			String text = String.valueOf(raw).trim();
			if (text.isEmpty() || text.contains(".") || text.contains("e") || text.contains("E")) {
				return null;
			}
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static int now() {
		return (int) (System.currentTimeMillis() / 1000);
	}
}
