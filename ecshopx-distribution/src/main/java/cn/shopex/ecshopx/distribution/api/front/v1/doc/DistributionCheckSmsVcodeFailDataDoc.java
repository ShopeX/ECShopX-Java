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
 * 仅 OpenAPI 文档；验证短信验证码失败 data（HTTP 200 嵌入 422，ResourceException → 方法级 DINGO_422，无 code 键）。文案：validation.required，（单缺）/ validation.required，validation.required，（双缺）/ 店铺或店铺联系手机不存在（无店铺/mobile 空或 0）/ 验证码错误（trim 精确匹配失败，**区分大小写**）。
 */
@Schema(name = "DistributionCheckSmsVcodeFailData")
public class DistributionCheckSmsVcodeFailDataDoc {

	@Schema(description = "错误文案（四种形态）", example = "验证码错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
