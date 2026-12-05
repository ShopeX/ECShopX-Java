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
 * 仅 OpenAPI 文档；H5 卡券详情业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO)）。
 * 证据（front DiscountCardController）：
 * ①company 属性非 Number/非数字串/≤0 → ResourceException「删除卡券失败，信息有误」（文案与语义不一致系源码原文）；
 * ②加载器查无卡券（company_id+card_id）→ ResourceException「该优惠券已失效」。
 * 均经 GlobalExceptionHandler DINGO 分支 → {"data":{message,status_code:422}}（无 code 键，无 errors 键）。
 */
@Schema(
		name = "KaquanFrontCardDetailBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class KaquanFrontCardDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontCardDetailBizFailDataDoc data;

	@Schema(name = "KaquanFrontCardDetailBizFailData")
	public static class KaquanFrontCardDetailBizFailDataDoc {

		@Schema(description = "错误文案（该优惠券已失效 / 删除卡券失败，信息有误）", example = "该优惠券已失效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}