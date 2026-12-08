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
 * 仅 OpenAPI 文档；微信开放平台回调参数缺失信封（**真实 HTTP 400**，标准 ApiResult）。
 *
 * <p>URL 校验 GET 的 signature/timestamp/nonce/echostr 均为 **required=true**，
 * 缺失时 Spring 抛 MissingServletRequestParameterException →
 * {@code GlobalExceptionHandler.handleMissingParam} → {@code ApiResult.fail(400, "缺少参数: " + name)}。
 */
@Schema(
		name = "WechatOpenCallbackMissingParam400Envelope",
		description = "回调必填 query 缺失（真实 HTTP 400，标准 ApiResult）")
public class WechatOpenCallbackMissingParam400EnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（缺少参数: {参数名}）", example = "缺少参数: echostr")
	public String msg;
}