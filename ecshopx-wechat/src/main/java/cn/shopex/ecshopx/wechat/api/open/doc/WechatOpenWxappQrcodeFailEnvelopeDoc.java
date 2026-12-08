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

package cn.shopex.ecshopx.wechat.api.open.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；小程序码 canonical 端点**业务失败**信封（**真实 HTTP 422**，标准 ApiResult）。
 *
 * <p>**与 H5 兼容路径不同**：`WxappLegacyQrcodeController` **没有 @DingoResponse**，
 * ResourceException 走 {@code GlobalExceptionHandler} 默认分支 →
 * {@code ResponseEntity.status(422).body(ApiResult.fail(422, message))}，即 {code,msg}。
 *
 * <p>已知文案：参数错误（company_id 非数字/≤0）、没有绑定小程序、
 * 小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效、
 * 小程序页面尚未发布或未通过审核（微信 41030）、获取小程序码失败：响应为空，以及微信其它 errmsg 透传。
 */
@Schema(
		name = "WechatOpenWxappQrcodeFailEnvelope",
		description = "小程序码业务失败（真实 HTTP 422，标准 ApiResult {code,msg}）")
public class WechatOpenWxappQrcodeFailEnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案",
			example = "参数错误",
			allowableValues = {
				"参数错误",
				"没有绑定小程序",
				"小程序 AppId 无效",
				"小程序码 page 无效",
				"小程序码 scene 无效",
				"小程序页面尚未发布或未通过审核",
				"获取小程序码失败：响应为空"
			})
	public String msg;
}