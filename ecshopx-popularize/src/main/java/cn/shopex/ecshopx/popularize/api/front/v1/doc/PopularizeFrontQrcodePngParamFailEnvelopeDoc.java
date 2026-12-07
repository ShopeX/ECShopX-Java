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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广码 PNG 参数失败信封（**HTTP 仍 200**，popularize front 类级
 * {@code @DingoResponse(badRequest = DINGO_400)} → {@code dingoStyleError(msg, embedded ?? 400)}
 * → {@code {"data":{message,status_code}}}，无 code/msg 键）。
 *
 * <p>可证文案与嵌入码（与 {@code PopularizeFrontNewQrcodePngParamFailEnvelope} 同形，独立命名以保持按端点归档）：
 * <ul>
 *   <li>非法的 company_id —— query company_id 非空白但解析非正 → status_code **400**（控制器，先于公司解析链）</li>
 *   <li>缺少小程序 appid —— appid 解析后仍为 null/空串/字面 "0" → status_code **400**（服务）</li>
 *   <li>小程序未绑定，请重新绑定 —— appid 未绑定到该公司 → status_code **400001**（嵌入业务码直接作 status_code）</li>
 * </ul>
 */
@Schema(
		name = "PopularizeFrontQrcodePngParamFailEnvelope",
		description = "推广码 PNG 参数失败信封（HTTP 200，data.status_code=400 或 400001）")
public class PopularizeFrontQrcodePngParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontQrcodePngParamFailDataDoc data;

	@Schema(name = "PopularizeFrontQrcodePngParamFailData")
	public static class PopularizeFrontQrcodePngParamFailDataDoc {

		@Schema(
				description = "错误文案（非法的 company_id / 缺少小程序 appid / 小程序未绑定，请重新绑定）",
				example = "小程序未绑定，请重新绑定")
		public String message;

		@Schema(
				description = "嵌入状态码（400 参数失败；**400001** 为未绑定分支的嵌入业务码；HTTP 仍为 200）",
				example = "400001")
		public Integer status_code;
	}
}