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
 * 仅 OpenAPI 文档；体验二维码参数/微信失败 data（message + status_code 422，无 code 键；HTTP 仍 200；方法级 DINGO_422）。
 */
@Schema(name = "WechatWxaTestQrcodeBizFailData")
public class WechatWxaTestQrcodeBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ wxaAppId 不能为空（缺失/空白/字符串0）/ 获取体验版二维码失败：响应为空 / 获取体验版二维码失败（微信返回 JSON 无 errmsg 或解析失败）/ 微信 errmsg 原文（响应为 JSON 错误 / WxErrorException → ResourceException，缺省「微信接口调用失败」）", example = "wxaAppId 不能为空")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
