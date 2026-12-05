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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 卡券详情 cardId 校验失败包装信封（**HTTP 仍 200**，类级 DINGO_400 → 嵌入 400）。
 * 证据：{@code DiscountCardDetailListService.validateCardIdForAdminDetail} 抛
 * BadRequestException("获取卡券的详细信息出错.", errors.card_id)；**专属 DiscountCardControllerExceptionAdvice
 * 仅绑定 admin 两个 Controller（assignableTypes），front 不适用** → 走 GlobalExceptionHandler
 * DINGO_400 分支（无嵌入码 → 400）→ {"data":{message,status_code:400}}，**fieldErrors 不展开（无 errors 键）**。
 * 空白 → validation.required；非整数串（^-?\d+$，负数可通过）/超 Long 范围 → validation.integer（仅内部 errors，不透出）。
 */
@Schema(
		name = "KaquanFrontCardDetailParam400Envelope",
		description = "cardId 校验失败包装信封（HTTP 200，data.status_code=400；无 errors 键）")
public class KaquanFrontCardDetailParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontCardDetailParam400DataDoc data;

	@Schema(name = "KaquanFrontCardDetailParam400Data")
	public static class KaquanFrontCardDetailParam400DataDoc {

		@Schema(description = "错误文案，固定：获取卡券的详细信息出错.", example = "获取卡券的详细信息出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}