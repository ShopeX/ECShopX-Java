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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云 Token 回调应答（PHP 原样 {code,msg,data}，**不套 ApiResult**）。
 *
 * <p>**两类失败的 HTTP 行为不同**：
 * <ul>
 *   <li>前置校验（验签/租户/防重放/报文非对象非数组）→ **真实 HTTP 400 / 403**</li>
 *   <li>业务层失败（TokenCallbackService）→ **HTTP 仍 200**，仅 body 的 code 为 400/403</li>
 * </ul>
 *
 * <p>data **恒空串**。成功 msg 恒 SUCCESS。
 */
@Schema(
		name = "ShuyunTokenCallbackAck",
		description = "数云 Token 回调应答（code/msg/data；data 恒空串；业务失败仍 HTTP 200）")
public class ShuyunTokenCallbackAckDoc {

	@Schema(
			description = "结果码（整数）：200 成功；400 报文/应用标识错误；403 配置或归属错误",
			example = "200",
			allowableValues = {"200", "400", "403"})
	public Integer code;

	@Schema(
			description = "结果标识（成功恒 SUCCESS）",
			example = "SUCCESS",
			allowableValues = {
				"SUCCESS",
				"INVALID_JSON",
				"INVALID_BODY",
				"MISSING_APP_ID",
				"INCONSISTENT_APP_ID",
				"UNKNOWN_AUTH_VALUE",
				"NO_APP_CONFIG",
				"COMPANY_MISMATCH",
				"APP_ID_REQUIRED",
				"UNKNOWN_APP",
				"AMBIGUOUS_PLAT_CODE",
				"CALLBACK_IDENTITY_SECRET_NOT_CONFIGURED",
				"INVALID_SIGN",
				"REPLAY_OR_STALE"
			})
	public String msg;

	@Schema(description = "**恒空串**（PHP 兼容占位）", example = "")
	public String data;
}