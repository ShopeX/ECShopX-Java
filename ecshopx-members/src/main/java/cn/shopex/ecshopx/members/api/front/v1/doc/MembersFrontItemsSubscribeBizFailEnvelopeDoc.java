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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 缺货订阅业务失败信封（**HTTP 仍 200**，双路径）：
 * BadRequestException → GlobalExceptionHandler DINGO_400 → {"data":{message,status_code:400}}——
 * 商品ID不能为空（path 空白）/ 商品ID格式不正确（非 ^[1-9]\d*$）/ 分销商ID格式不正确（query 非整数）；
 * ResourceException → MembersFrontV1ExceptionAdvice → {"data":{message,status_code:422}}——
 * 商品不存在（新订阅时 items 主键未命中；取消分支不校验）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontItemsSubscribeBizFailEnvelope",
		description = "缺货订阅业务失败信封（HTTP 200，data.status_code=400/422）")
public class MembersFrontItemsSubscribeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontItemsSubscribeBizFailDataDoc data;

	@Schema(name = "MembersFrontItemsSubscribeBizFailData")
	public static class MembersFrontItemsSubscribeBizFailDataDoc {

		@Schema(description = "错误文案：商品ID不能为空 / 商品ID格式不正确 / 分销商ID格式不正确（400）/ 商品不存在（422）", example = "商品不存在")
		public String message;

		@Schema(description = "嵌入状态码（HTTP 仍为 200）：400 参数 / 422 商品未命中", example = "422")
		public Integer status_code;
	}
}
