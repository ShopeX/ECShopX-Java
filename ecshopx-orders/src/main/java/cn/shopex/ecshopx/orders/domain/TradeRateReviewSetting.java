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

package cn.shopex.ecshopx.orders.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/** 评价审核设置表 */
@Data
@MpTable(value = "trade_rate_review_setting", comment = "评价审核设置表")
public class TradeRateReviewSetting {

	@MpId(value = "company_id", type = IdType.INPUT, columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(
			value = "global_review_enabled",
			columnType = "boolean",
			comment = "全局审核。1:开启；0:关闭",
			defaultValue = "1")
	private Boolean globalReviewEnabled;

	@MpField(value = "reject_enabled", columnType = "boolean", comment = "拒绝提交。1:启用；0:停用", defaultValue = "1")
	private Boolean rejectEnabled;

	@MpField(
			value = "sensitive_enabled",
			columnType = "boolean",
			comment = "敏感词命中审核。1:启用；0:停用",
			defaultValue = "1")
	private Boolean sensitiveEnabled;

	@MpField(
			value = "low_star_enabled",
			columnType = "boolean",
			comment = "低星评论审核。1:启用；0:停用",
			defaultValue = "1")
	private Boolean lowStarEnabled;

	@MpField(
			value = "low_star_threshold",
			columnType = "integer",
			length = 1,
			comment = "低星阈值，1-5；评分低于或等于该星级则待审核",
			defaultValue = "2")
	private Integer lowStarThreshold;

	@MpField(
			value = "image_enabled",
			columnType = "boolean",
			comment = "含图评论审核。1:启用；0:停用",
			defaultValue = "1")
	private Boolean imageEnabled;

	@MpField(value = "created", columnType = "integer", comment = "创建时间")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", comment = "更新时间")
	private Integer updated;
}
