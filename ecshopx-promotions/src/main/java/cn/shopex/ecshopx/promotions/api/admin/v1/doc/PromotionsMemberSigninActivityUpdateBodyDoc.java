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
import java.util.List;

/**
 * 仅 OpenAPI 文档；编辑会员签到活动请求体（PUT /member-signin/activities/{id}，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 MemberSignInActivityService.updateActivity + MemberSigninActivitySaveRules.validateForUpdate。
 * **config_version 乐观锁必填**：缺失/＜1 → 422 冲突文案；与 DB 不等 / UPDATE 0 行 → **真实 HTTP 409**。
 * ended 活动只读；in_progress 须 begin≥now 且 end≥now；not_started 须 begin≥now。
 */
@Schema(name = "PromotionsMemberSigninActivityUpdateBody")
public class PromotionsMemberSigninActivityUpdateBodyDoc {

	@Schema(description = "配置乐观锁版本（**必填 ≥1 整数**，取详情/列表 config_version；缺失/非法 → 422「活动配置已被他人修改，请刷新后重试」；"
			+ "**与 DB 当前值不等或并发 UPDATE 0 行 → 真实 HTTP 409 同文案**；成功后 +1）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object config_version;

	@Schema(description = "活动名称（**必填**，trim 后 1-50 字符；否则 422「活动名称不合法」）",
			example = "双12累计签到(改)", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "开始时间（**必填 Unix 秒**，整数或纯数字字符串；缺失/非法/begin>end → 422「活动时间不合法」；"
			+ "**进行中/未开始活动均须 begin≥now；进行中另须 end≥now**；与本公司其他活动区间重叠（排除自身，含边界）→ 422「活动时间与已有活动冲突」）",
			example = "1765296000", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object begin_time;

	@Schema(description = "结束时间（**必填 Unix 秒**，格式同 begin_time）",
			example = "1765555200", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "阶梯奖励数组（**必填非空**；校验同创建：tier_count 1..periodDays 唯一、points/coupon 至少一项、券有效性；"
			+ "**全删重建**（DELETE 全部旧阶梯 + INSERT 新行按 tier_count 升序））",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<PromotionsMemberSigninActivityCreateBodyDoc.PromotionsMemberSigninTierBodyDoc> tiers;
}