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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；show_marketing_activity 附加 marketingActivityList 行（selectOngoingMarketingActivitiesForDistributor 13 列 snake 原样；进行中活动 source_type=distributor）。
 */
@Schema(name = "DistributionIsValidMarketingRow")
public class DistributionIsValidMarketingRowDoc {

	@Schema(description = "活动 id")
	public Long marketing_id;

	@Schema(description = "活动类型")
	public String marketing_type;

	@Schema(description = "活动名称")
	public String marketing_name;

	@Schema(description = "条件类型")
	public String condition_type;

	@Schema(description = "条件值")
	public String condition_value;

	@Schema(description = "促销标签")
	public String promotion_tag;

	@Schema(description = "适用等级")
	public String valid_grade;

	@Schema(description = "参与限制")
	public Object join_limit;

	@Schema(description = "开始时间（秒）")
	public Long start_time;

	@Schema(description = "结束时间（秒）")
	public Long end_time;

	@Schema(description = "可重复参与")
	public Object canjoin_repeat;

	@Schema(description = "适用店铺")
	public Object use_shop;

	@Schema(description = "分摊比例")
	public Object in_proportion;
}
