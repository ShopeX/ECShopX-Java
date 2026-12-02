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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；批量主动延期付费会员请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code VipGradeController.batchReceiveMemberCard} → merge → 读取 vip_grade_id/add_day/filter/users；
 * vip_grade_id null/非 Long → BadRequest「vip_grade_id 无效」；add_day null/非整数/≤0 →「延期天数无效」；
 * filter="users" 时 users 字符串原样/其他类型 JSON 序列化（失败 →「users 格式错误」），
 * 服务层解析为数组逐行读 user_id（必填，非法 →「users 格式错误」）/mobile（可选）；非数组 JSON → 静默无操作。
 * filter="expired" → 按等级 lv_type 统计过期会员（vip_grade_rel_user.end_date<now）：≤50 同步延期（取前 100），
 * >50 派发 job:193 异步任务全量分页延期；其他 filter 值 → 无操作仍成功。
 */
@Schema(
		name = "VipGradeBatchActiveDelayBody",
		description =
				"批量主动延期付费会员入参（读取 vip_grade_id/add_day/filter/users；query/form 与 JSON body 合并，body 覆盖）")
public class VipGradeBatchActiveDelayBodyDoc {

	@Schema(
			description = "付费会员等级 ID（必填；数值或整数串；null/非 Long → 包装 422「vip_grade_id 无效」；等级查无 → 包装 422「无效会员卡等级」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object vip_grade_id;

	@Schema(
			description = "延期天数（必填正整数；null/非整数/≤0 → 包装 422「延期天数无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "30")
	public Object add_day;

	@Schema(
			description =
					"延期对象筛选（expired → 该等级 lv_type 的过期会员：≤50 同步延期、>50 派发 job:193 异步任务；"
							+ "users → 按 users 列表延期；其他值/缺省 → 无操作仍成功）",
			example = "users")
	public String filter;

	@ArraySchema(
			arraySchema = @Schema(
					description =
							"指定会员列表（仅 filter=users 时读取；数组或 JSON 数组串；非数组 JSON → 静默无操作；"
									+ "序列化失败/行 user_id 缺失非法 → 包装 422「users 格式错误」）"),
			schema = @Schema(implementation = UserRowDoc.class))
	public List<Object> users;

	@Schema(name = "VipGradeBatchActiveDelayUserRow", description = "指定会员行")
	public static class UserRowDoc {

		@Schema(description = "会员用户 ID（必填；数值或整数串；缺失/非法 → 包装 422「users 格式错误」）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
		public Object user_id;

		@Schema(description = "手机号（可选；null → 空串；非空 trim 加密存入订单）", example = "13800000000")
		public String mobile;
	}
}