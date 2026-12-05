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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；短信验证码失败 data（HTTP 200 嵌入 422，ResourceException → 方法级 DINGO_422，无 code 键）。文案：validation.required，（缺失项**逐项追加**，可 1~3 段）/ 手机验证码类型错误（type 非 bind）/ 店铺或店铺联系手机不存在（id 非 Long/店铺无/mobile 空或 0）/ 验证码错误（图片码不匹配或过期）/ 验证码发送过多（同手机号当日 ≥5 次）。
 */
@Schema(name = "DistributionSmsCodeFailData")
public class DistributionSmsCodeFailDataDoc {

	@Schema(description = "错误文案（五种形态）", example = "验证码错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
