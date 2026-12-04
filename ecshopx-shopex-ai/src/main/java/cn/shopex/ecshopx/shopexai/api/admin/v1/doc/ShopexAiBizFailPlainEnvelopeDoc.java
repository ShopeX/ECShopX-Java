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


package cn.shopex.ecshopx.shopexai.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；无 @DingoResponse 控制器的 BadRequestException → **真实 HTTP 400** 标准 ApiResult {code:400,msg}（NON_NULL，data 省略）。
 */
@Schema(name = "ShopexAiBizFailPlainEnvelope")
public class ShopexAiBizFailPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（穿搭模型不存在 / 模特图地址无效 / 穿搭日志写入失败）", example = "穿搭模型不存在")
	public String msg;
}
