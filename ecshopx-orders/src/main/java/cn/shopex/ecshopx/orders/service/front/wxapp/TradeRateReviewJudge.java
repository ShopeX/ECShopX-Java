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

package cn.shopex.ecshopx.orders.service.front.wxapp;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconType;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewSetting;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReviewSettingMapper;
import cn.shopex.ecshopx.orders.service.admin.TradeRateLexiconMatch;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** C 端提交/重提审核判定：读库内设置与词库，不读前端临时开关。 */
@Service
public class TradeRateReviewJudge {

	static final String FORBIDDEN_MESSAGE = "评价包含禁用词，无法提交";

	private final TradeRateReviewSettingMapper settingMapper;
	private final TradeRateLexiconMapper lexiconMapper;

	public TradeRateReviewJudge(
			TradeRateReviewSettingMapper settingMapper, TradeRateLexiconMapper lexiconMapper) {
		this.settingMapper = settingMapper;
		this.lexiconMapper = lexiconMapper;
	}

	public void assertSubmitAllowed(long companyId, List<String> contents) {
		Flags flags = load(companyId);
		if (flags.globalReviewEnabled || !flags.rejectEnabled) {
			return;
		}
		List<String> forbidden = wordNames(companyId, TradeRateLexiconType.FORBIDDEN);
		if (contents == null) {
			return;
		}
		for (String content : contents) {
			if (hitsAny(content, forbidden)) {
				throw new ResourceException(FORBIDDEN_MESSAGE);
			}
		}
	}

	public String decideStatus(long companyId, String content, int star, boolean hasImage) {
		Flags flags = load(companyId);
		if (flags.globalReviewEnabled) {
			return TradeRateReviewStatus.PENDING;
		}
		if (flags.sensitiveEnabled
				&& hitsAny(content, wordNames(companyId, TradeRateLexiconType.SENSITIVE))) {
			return TradeRateReviewStatus.PENDING;
		}
		if (flags.lowStarEnabled && star <= flags.lowStarThreshold) {
			return TradeRateReviewStatus.PENDING;
		}
		if (flags.imageEnabled && hasImage) {
			return TradeRateReviewStatus.PENDING;
		}
		return TradeRateReviewStatus.PUBLISHED;
	}

	public static boolean hasValidImage(List<String> pics) {
		if (pics == null || pics.isEmpty()) {
			return false;
		}
		for (String pic : pics) {
			if (StringUtils.hasText(pic)) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasValidImage(String ratePic, Integer ratePicNum) {
		if (ratePicNum != null && ratePicNum > 0 && StringUtils.hasText(ratePic)) {
			for (String part : ratePic.split(",")) {
				if (StringUtils.hasText(part)) {
					return true;
				}
			}
		}
		return StringUtils.hasText(ratePic) && hasValidImage(List.of(ratePic.split(",")));
	}

	private Flags load(long companyId) {
		TradeRateReviewSetting row = settingMapper.selectById(companyId);
		if (row == null) {
			return Flags.defaults();
		}
		int threshold = row.getLowStarThreshold() == null ? 2 : row.getLowStarThreshold();
		return new Flags(
				flag(row.getGlobalReviewEnabled(), true),
				flag(row.getRejectEnabled(), true),
				flag(row.getSensitiveEnabled(), true),
				flag(row.getLowStarEnabled(), true),
				threshold,
				flag(row.getImageEnabled(), true));
	}

	private List<String> wordNames(long companyId, String type) {
		List<TradeRateLexicon> rows =
				lexiconMapper.selectList(
						new LambdaQueryWrapper<TradeRateLexicon>()
								.eq(TradeRateLexicon::getCompanyId, companyId)
								.eq(TradeRateLexicon::getWordType, type));
		List<String> names = new ArrayList<>();
		if (rows == null) {
			return names;
		}
		for (TradeRateLexicon row : rows) {
			if (row != null && type.equals(row.getWordType()) && StringUtils.hasText(row.getWordName())) {
				names.add(row.getWordName());
			}
		}
		return names;
	}

	private static boolean hitsAny(String content, List<String> words) {
		for (String word : words) {
			if (TradeRateLexiconMatch.contains(content, word)) {
				return true;
			}
		}
		return false;
	}

	private static boolean flag(Boolean value, boolean defaultValue) {
		return value == null ? defaultValue : value;
	}

	private record Flags(
			boolean globalReviewEnabled,
			boolean rejectEnabled,
			boolean sensitiveEnabled,
			boolean lowStarEnabled,
			int lowStarThreshold,
			boolean imageEnabled) {
		static Flags defaults() {
			return new Flags(true, true, true, true, 2, true);
		}
	}
}
