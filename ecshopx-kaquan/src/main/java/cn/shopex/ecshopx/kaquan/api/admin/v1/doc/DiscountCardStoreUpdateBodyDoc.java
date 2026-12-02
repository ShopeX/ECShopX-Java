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
 * 仅 OpenAPI 文档；修改卡券库存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.updateCardStore} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code DiscountCardStoreUpdateService.updateStore}：仅读取 card_id/type/quantity 三键，其余键不读取。
 * company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）。
 * **幂等空操作**：card_id null/空白/非整数/查无行 → 直接返回成功 {status:true}（不报错）。
 * type 必须 increase/reduce（否则 BadRequest 包装 422）；quantity 前置校验负数拒绝，
 * 服务层 null/空白/非整数按 0、取绝对值；reduce后低于已领取数时钳制为已领取数；结果 >2147483647 → Resource 包装 422。
 */
@Schema(
		name = "DiscountCardStoreUpdateBody",
		description = "修改卡券库存入参（仅 card_id/type/quantity 被读取；query/form 与 JSON body 合并，body 覆盖）")
public class DiscountCardStoreUpdateBodyDoc {

	@Schema(
			description =
					"卡券 ID（数值或整数串；null/空白/非整数/查无行 → **静默成功** {status:true}，不报错；正负均可解析，按 company_id+card_id 查行）",
			example = "1")
	public Object card_id;

	@Schema(
			description = "调整方向（必填；trim 后仅 increase 增加 / reduce 减少；其他值 → 包装 422「type 仅支持 increase 或 reduce」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "increase")
	public String type;

	@Schema(
			description =
					"调整量（前置校验：可解析为 long 且 <0 → 包装 422「修改库存出错,请输入大于0的整数」；null/空白/非整数不拦截，服务层按 0 处理；"
							+ "服务层取绝对值（Long.MIN_VALUE → 包装 422 同文案）；increase → 原库存+量；reduce → 原库存-量，"
							+ "若结果 ≤ 已领取数则钳制为已领取数；最终 >2147483647 → 包装 422「库存字段超出最大值」）",
			example = "10")
	public Object quantity;
}