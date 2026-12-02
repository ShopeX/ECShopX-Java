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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定设计师作品与商品业务失败包装信封（**HTTP 仍 200**）。
 * 证据：类级 @DingoResponse(resource=DINGO_FIXED) → GlobalExceptionHandler.handleResourceByAnnotation
 * 固定 dingoStyleError(msg,422)（不读嵌入码，无 code 键；GlobalExceptionHandler 不展开 fieldErrors，
 * bind 校验虽构造 fieldErrors 但抛出时未携带 → 响应无 errors 键）。
 * 文案：422 Unprocessable Content（item_id/design_id 缺失或 design_id 非字符串/空串）/
 * item_id 参数无效（归一化后无有效正整数）/ 无法获取公司ID（JWT company_id null/空白/非数字/≤0）。
 */
@Schema(
		name = "KujialeBindItemBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code 固定 422；DINGO_FIXED；无 code/errors 键）")
public class KujialeBindItemBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeBindItemBizFailDataDoc data;

	@Schema(name = "KujialeBindItemBizFailData")
	public static class KujialeBindItemBizFailDataDoc {

		@Schema(
				description = "错误文案：422 Unprocessable Content / item_id 参数无效 / 无法获取公司ID",
				example = "422 Unprocessable Content")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}