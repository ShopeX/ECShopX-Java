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
 * 仅 OpenAPI 文档；解绑设计师作品与商品业务失败包装信封（**HTTP 仍 200**）。
 * 证据：类级 @DingoResponse(resource=DINGO_FIXED) → GlobalExceptionHandler.handleResourceByAnnotation
 * 固定 dingoStyleError(msg,422)（不读嵌入码，无 code/errors 键）。
 * 文案：参数格式错误，需要传入数组格式（body 为 JSON null）/ 无法获取公司ID（JWT company_id null/空白/非数字/≤0）/
 * 解绑失败：{msg}（逐行处理异常）。
 */
@Schema(
		name = "KujialeUnbindItemBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code 固定 422；DINGO_FIXED；无 code/errors 键）")
public class KujialeUnbindItemBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeUnbindItemBizFailDataDoc data;

	@Schema(name = "KujialeUnbindItemBizFailData")
	public static class KujialeUnbindItemBizFailDataDoc {

		@Schema(
				description = "错误文案：参数格式错误，需要传入数组格式 / 无法获取公司ID / 解绑失败：{msg}",
				example = "参数格式错误，需要传入数组格式")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}