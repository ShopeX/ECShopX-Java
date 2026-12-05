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
 * 仅 OpenAPI 文档；H5 删除用户券参数失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code UserDiscountController.DeleteUserCard}——id 与 code 均空白/字面 0
 * → ResourceException「核销卡券失败,code码 和 卡券id 二选一必填.」（源码原文，含空格与句号）。
 * 会话/company 缺陷走共用「删除卡券失败，信息有误」（见 KaquanFrontUserAuthBizFailEnvelope）。
 */
@Schema(
		name = "KaquanFrontRemoveCardBizFailEnvelope",
		description = "删除用户券参数失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontRemoveCardBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontRemoveCardBizFailDataDoc data;

	@Schema(name = "KaquanFrontRemoveCardBizFailData")
	public static class KaquanFrontRemoveCardBizFailDataDoc {

		@Schema(description = "错误文案，固定：核销卡券失败,code码 和 卡券id 二选一必填.", example = "核销卡券失败,code码 和 卡券id 二选一必填.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}