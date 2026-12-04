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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；回寄参数失败 data（BadRequestException → 类级 DINGO_400 → **嵌入 400**；HTTP 仍 200）。
 * 文案全角逗号拼接：售后单号必填 / 企业ID必填 / 用户ID必填 / 物流公司不能为空 / 物流单号不能为空,运单号不能小于6,运单号不能大于20（长度 6..30）。
 */
@Schema(name = "AftersalesFrontSendbackParam400Data")
public class AftersalesFrontSendbackParam400DataDoc {

	@Schema(description = "错误文案（拼接或单条）", example = "物流公司不能为空，物流单号不能为空,运单号不能小于6,运单号不能大于20")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200；DINGO_400）", example = "400")
	public Integer status_code;
}
