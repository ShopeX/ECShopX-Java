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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员签到活动列表行（MemberSigninActivitySaveRules.toActivitySummary(row, now, null)，恒 7 键，**无 tiers**——详情才含）。
 * 类型证据 MemberSigninActivity 域。display_status 动态计算（不落库）：end<begin → ended；now<begin → not_started；
 * begin≤now≤end → in_progress；now>end → ended。config_version null → 1（乐观锁）。
 */
@Schema(name = "PromotionsMemberSigninActivityListRow")
public class PromotionsMemberSigninActivityListRowDoc {

	@Schema(description = "活动 ID", example = "1")
	public Long id;

	@Schema(description = "活动名称", example = "双12累计签到")
	public String name;

	@Schema(description = "开始时间（Unix 秒；null → 0）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒；null → 0）", example = "1765555200")
	public Long end_time;

	@Schema(description = "展示态（计算）：not_started 未开始 / in_progress 进行中（begin≤now≤end）/ ended 已结束（含 end<begin）",
			example = "in_progress")
	public String display_status;

	@Schema(description = "配置乐观锁版本（null → 1）", example = "1")
	public Long config_version;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;
}