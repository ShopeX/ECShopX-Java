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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；主动延期付费会员请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code VipGradeController.receiveMemberCard} → merge → 仅读取 user_id/mobile/vipGradeAddDay 三键；
 * user_id null/非 Long → BadRequest「user_id 无效」；vipGradeAddDay null → 空串 → 服务层 BadRequest「vipGradeAddDay 格式错误」，
 * 字符串原样、其他类型 JSON 序列化（失败 →「vipGradeAddDay 格式错误」）。
 * 服务层 {@code VipGradeOrderReceiveService.receiveMemberCard}：JSON 数组 → 逐对象元素处理；JSON 对象 → **键名任意**、逐对象值处理；
 * 每行读 day（数值/整数串，≤0/缺失/非法 → 静默跳过该行）与 vip_grade_id（asLong 缺省 0）；
 * vip_grade_id 超 int 范围 → BadRequest「vip_grade_id 超出允许范围」；等级不存在 → Resource「没有该会员卡」；已禁用 →「会员卡已禁用」。
 */
@Schema(
		name = "VipGradeActiveDelayBody",
		description =
				"主动延期付费会员入参（仅 user_id/mobile/vipGradeAddDay 被读取；query/form 与 JSON body 合并，body 覆盖）")
public class VipGradeActiveDelayBodyDoc {

	@Schema(
			description = "会员用户 ID（必填；数值或整数串；null/非 Long → 包装 422「user_id 无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "10")
	public Object user_id;

	@Schema(description = "手机号（可选；null → 空串；非空 trim 后加密存入订单 mobile 列）", example = "13800000000")
	public String mobile;

	@Schema(
			description =
					"延期配置（必填；JSON 数组串/数组，或 JSON 对象串/对象——**对象键名任意**，逐对象值处理；"
							+ "每元素为 {day, vip_grade_id}；day ≤0/缺失/非法 → 静默跳过该行；null/空白/非法 JSON/非数组对象 → 包装 422「vipGradeAddDay 格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"vip_grade_id\":1,\"day\":30}]")
	public Object vipGradeAddDay;

	@Schema(name = "VipGradeActiveDelayRow", description = "单条延期配置（vipGradeAddDay 数组元素或对象值）")
	public static class DelayRowDoc {

		@Schema(description = "延期天数（数值或整数串；≤0/缺失/非法 → 静默跳过该行）", example = "30")
		public Object day;

		@Schema(
				description =
						"付费会员等级 ID（asLong 缺省 0；超 int 范围 → 包装 422「vip_grade_id 超出允许范围」；"
								+ "等级不存在 → 包装 422「没有该会员卡」；已禁用 →「会员卡已禁用」）",
				example = "1")
		public Object vip_grade_id;
	}
}