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
 * 仅 OpenAPI 文档；H5 会员码生成失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code MemberBarcodeGenerateService.generateBarCode}——条码/二维码生成异常 → ResourceException「会员码生成失败」。
 */
@Schema(name = "MembersFrontBarcodeBizFailEnvelope", description = "会员码生成失败（HTTP 200，data.status_code=422）")
public class MembersFrontBarcodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontBarcodeBizFailDataDoc data;

	@Schema(name = "MembersFrontBarcodeBizFailData")
	public static class MembersFrontBarcodeBizFailDataDoc {

		@Schema(description = "错误文案，固定：会员码生成失败", example = "会员码生成失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
