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
 * 仅 OpenAPI 文档；删除卡券请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.deleteDiscountCard}：{@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）；
 * company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）；authorizer_appid 取 JWT（微信映射清理用）。
 * **仅读取 card_id**：{@code DiscountCardDeleteFacadeService.parseAndValidateCardId}——null/空白 → BadRequest「删除卡券出错.」
 * + errors.card_id=["validation.required"]；非整数串（正则 ^-?\d+$，**负数可通过校验**）/超 Long 范围 → errors.card_id=["validation.integer"]；
 * 经 {@code DiscountCardControllerExceptionAdvice}（HIGHEST_PRECEDENCE，仅处理 BadRequest）→ HTTP 200 {data:{message,errors,status_code:422}}。
 * 已有会员领取（user_discount 计数>0）→ Resource「删除优惠券失败,已有会员领取」→ 全局 Dingo 包装 422。其余键不读取。
 */
@Schema(
		name = "DiscountCardDeleteBody",
		description = "删除卡券入参（仅 card_id 被读取；query/form 与 JSON body 合并，body 覆盖，Activated 选店最后写回）")
public class DiscountCardDeleteBodyDoc {

	@Schema(
			description =
					"卡券 ID（必填；整数串（正则 ^-?\\d+$，负数可通过校验）；null/空白 → 包装 422「删除卡券出错.」+ errors.card_id=[\"validation.required\"]；"
							+ "非整数/超 Long 范围 → errors.card_id=[\"validation.integer\"]；行不存在亦成功（幂等）；已有会员领取 → 包装 422「删除优惠券失败,已有会员领取」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object card_id;
}