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
 * 仅 OpenAPI 文档；H5 等级绑定券列表业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController.getCardListByBindType）：
 * company 属性缺陷 → 「删除卡券失败，信息有误」（共用文案）；grade_id 空白/非 Long/<1 → 「等级设置ID必传」；
 * type 空白 → 「类型必传」。（type 非空但非法走 BadRequest 嵌入 400，见 KaquanFrontBindCardListParam400Envelope。）
 */
@Schema(
		name = "KaquanFrontBindCardListBizFailEnvelope",
		description = "绑定券列表业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontBindCardListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontBindCardListBizFailDataDoc data;

	@Schema(name = "KaquanFrontBindCardListBizFailData")
	public static class KaquanFrontBindCardListBizFailDataDoc {

		@Schema(description = "错误文案（等级设置ID必传 / 类型必传 / 删除卡券失败，信息有误）", example = "等级设置ID必传")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}