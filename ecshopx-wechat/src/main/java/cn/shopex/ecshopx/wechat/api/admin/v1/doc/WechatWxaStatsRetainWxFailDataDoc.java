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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；访问留存微信 datacube 业务失败 data（message + status_code=嵌入原值，无 code 键；HTTP 仍 200）。
 * WxErrorException → toBadRequestOrUnauthorized：errcode=-1 → BadRequest(「微信系统繁忙, 请稍后重试」,500)；其他 errcode → BadRequest(errmsg, errcode)（**status_code 为微信 errcode 原值**，如 61500 等）。
 * errcode 40001/40014/41001/42001 → UnauthorizedException → 真实 401（不走此形态）。
 */
@Schema(name = "WechatWxaStatsRetainWxFailData")
public class WechatWxaStatsRetainWxFailDataDoc {

	@Schema(description = "错误文案：微信系统繁忙, 请稍后重试（errcode -1）/ 微信 errmsg 原文（其他 errcode）", example = "微信系统繁忙, 请稍后重试")
	public String message;

	@Schema(description = "嵌入状态码：500（errcode -1）或微信 errcode 原值（HTTP 仍为 200）", example = "500")
	public Integer status_code;
}
