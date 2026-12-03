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
 * 仅 OpenAPI 文档；编辑会员任务请求体（PUT /member-tasks/{taskId}，标准 @RequestBody(required=false) Map；不读取 query）。
 * 证据 MemberTaskSaveService.update：**仅 draft 可编辑**（否则 422「仅待发布状态可编辑」）；查无 → 嵌入 404「任务不存在」；
 * config_version 乐观锁（ConflictException → 真实 409）；类型不可改；其余校验同创建。
 */
@Schema(name = "PromotionsMemberTaskUpdateBody")
public class PromotionsMemberTaskUpdateBodyDoc {

	@Schema(description = "配置乐观锁版本（**必填 ≥1 整数**，取详情 config_version；**缺失/非法/≤0/与 DB 不等/UPDATE 0 行 → 真实 HTTP 409**"
			+ "「任务配置已被他人修改，请刷新后重试」；成功后 +1）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object config_version;

	@Schema(description = "任务名称（**必填**，trim 后 1-100 字符；缺失 → 422「请填写任务名称」；超长 → 422「任务名称不能超过100字」）",
			example = "首单奖励", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "开始时间（**必填 Unix 秒** 1..Integer.MAX，整数或纯数字字符串；缺失/非法 → 422「请填写任务开始和结束时间」；"
			+ "**begin≥end → 422「结束时间必须晚于开始时间」（相等拒绝）**）",
			example = "1765296000", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object begin_time;

	@Schema(description = "结束时间（**必填 Unix 秒**，格式同 begin_time；**end≤now → 422「结束时间必须晚于当前时间」**；仅 draft 可编辑故 end 必在未来）",
			example = "1765555200", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "一级类型（**须与 DB 原值一致**（null 视为须原值为 null）；不一致 → 422「任务类型不可修改」；不做已知对校验）",
			example = "newcomer", requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"newcomer", "purchase", "share", "behavior"})
	public String type_category;

	@Schema(description = "二级类型（newcomer: first_order/profile；purchase: single_spend/total_spend；share: share_order/invite_register；"
			+ "behavior: sign_in/browse/favorite）",
			example = "first_order", requiredMode = Schema.RequiredMode.REQUIRED)
	public String type_detail;

	@Schema(description = "任务频次（**必填** once 单次 / cycle 周期；否则 422「任务频次配置无效」）",
			example = "once", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"once", "cycle"})
	public String frequency_type;

	@Schema(description = "周期单位（frequency_type=cycle 时**必填** daily/weekly/monthly，否则 422「任务频次配置无效」；once 时忽略置 null）",
			example = "daily", allowableValues = {"daily", "weekly", "monthly"})
	public String frequency_period;

	@Schema(description = "参与人群（**必填** unlimited 不限 / visible 指定可见 / hidden 指定隐藏；否则 422「请配置可见人群标签」）",
			example = "unlimited", requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"unlimited", "visible", "hidden"})
	public String audience_mode;

	@Schema(description = "人群标签 ID 数组（visible/hidden 时**必填非空**（正整数元素，非法元素忽略后仍须非空）；数组或 JSON 字符串；否则 422「请配置可见人群标签」）",
			example = "[1,2]")
	public List<Object> audience_tag_ids;

	@Schema(description = "标签组合（visible/hidden 时**必填** intersection 交集 / union 并集；否则同 422；unlimited 时忽略置 null）",
			example = "union", allowableValues = {"intersection", "union"})
	public String audience_tag_combine;

	@Schema(description = "任务规则说明（**必填非空**；否则 422「请填写任务规则说明」）",
			example = "完成首笔订单即可领取奖励", requiredMode = Schema.RequiredMode.REQUIRED)
	public String task_rule;

	@Schema(description = "奖励配置（**必填对象**（或 JSON 字符串）：points>0 数字 / coupon_id>0 整数至少一项；present-but-invalid 亦拒绝；"
			+ "否则 422「请至少配置一种奖励」；原样序列化落库）",
			example = "{\"points\":10,\"coupon_id\":10}", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object reward_config;

	@Schema(description = "类型专属规则（对象或 JSON 字符串；**购买类 first_order/single_spend/total_spend/share_order 必填**："
			+ "goods_scope unlimited/items/category + need_receipt bool/数字必填；items → item_ids 非空正整数数组；category → category_ids 同；"
			+ "amount_fen 可选 ≥0；distributor_ids 可选正整数数组。**share_order 另需 share_cover/share_title/share_jump_page 非空**；"
			+ "invite_register 需同 3 分享键；browse 需 page 非空 + stay_seconds 可选 ≥0；favorite 可选 item_ids/distributor_ids；"
			+ "profile/sign_in **必须为空对象**；其他缺失 → \\\"{}\\\"。category_list/distributor_list/item_list 展示键落库前剔除。违规 → 422「任务规则配置无效」）",
			example = "{\"goods_scope\":\"unlimited\",\"need_receipt\":true}")
	public Object rule_config;

	@Schema(description = "跳转页面（可选；空白 → null）", example = "pages/index")
	public String jump_page;
}
