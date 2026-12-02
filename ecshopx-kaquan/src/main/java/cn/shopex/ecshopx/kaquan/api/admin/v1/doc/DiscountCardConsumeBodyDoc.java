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
 * 仅 OpenAPI 文档；兑换券核销请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DiscountCardController.consumeExCard} → {@code DiscountCardConsumeExCardRequestMergeService.merge}
 * （query/form 每键取首值 + JSON body 非 null 键 toString 覆盖；**不合并 Activated 选店属性**，与创建/修改 merge 不同）；
 * 仅读取 code 与 distributor_id 两键，其余键不读取。company_id 取 JWT Number 且 >0（否则真实 401 包装 401001）。
 * code 经 {@code ConsumeExCardCodeParser.parse}：按首个 "-" 拆两段，头段须正 Long（user_card_id），尾段非空（verify_segment）；
 * 缺失/空白/格式错误 → BadRequest「code 错误」→ 专属 Advice 包装 HTTP 200 {data:{message:"code 错误",status_code:422}}（无 errors 键）。
 * verify_segment 须等于 {@code UserDiscountVerifyCodeService.crcCode10}(user_discount.code + rel_distributor_ids + rel_item_ids)
 * （CRC32 十进制 10 位前导零），否则软失败「兑换码错误」。
 */
@Schema(
		name = "DiscountCardConsumeBody",
		description = "兑换券核销入参（仅 code 与 distributor_id 被读取；query/form 与 JSON body 合并，body 覆盖；无 Activated 选店注入）")
public class DiscountCardConsumeBodyDoc {

	@Schema(
			description =
					"核销码（必填；格式 \"{user_card_id}-{verify_segment}\"：头段为用户兑换券 ID（正整数），"
							+ "尾段为 10 位校验段 = CRC32(user_discount.code + rel_distributor_ids + rel_item_ids) 十进制前导零补齐；"
							+ "缺失/空白/无 \"-\"/头段非正整数 → 包装 422「code 错误」；校验段不匹配 → 软失败 status=false「兑换码错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "123-0305419896")
	public String code;

	@Schema(
			description =
					"核销店铺 ID（可选；数值或数字串；须与券面 rel_distributor_ids 相等（数值比较，失败回退字符串相等），"
							+ "否则软失败 status=false「兑换券核销失败，店铺错误」并返回可选店铺列表；同时作为核销订单的 distributor_id（非法/缺省按 0）",
			example = "1")
	public Object distributor_id;
}