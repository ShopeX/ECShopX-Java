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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；数云线下权益回调**前置校验失败**信封（真实 HTTP 400 / 403，**只有 code 与 message 两键**）。
 *
 * <p>由 InboundSignedCallbackPreparer 在 OFFLINE_BENEFIT 模式下产出：
 * <ul>
 *   <li>HTTP 400 / code 400：INVALID_JSON（body 非 JSON 对象）</li>
 *   <li>HTTP 403 / code 403：APP_ID_REQUIRED、UNKNOWN_APP、AMBIGUOUS_PLAT_CODE、
 *       AMBIGUOUS_BENEFIT_ID、OFFLINE_BENEFIT_NOT_REGISTERED、
 *       CALLBACK_IDENTITY_SECRET_NOT_CONFIGURED、INVALID_SIGN、REPLAY_OR_STALE、
 *       SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE</li>
 * </ul>
 *
 * <p>**与业务 422 信封不同：这里没有 data 键**。
 */
@Schema(
		name = "ShuyunOfflineBenefitPrepareFailEnvelope",
		description = "数云线下权益回调前置校验失败（HTTP 400/403；仅 code/message，无 data）")
public class ShuyunOfflineBenefitPrepareFailEnvelopeDoc {

	@Schema(
			description = "错误码（整数；400 表示报文非法，403 表示租户/签名/资格校验失败）",
			example = "403",
			allowableValues = {"400", "403"})
	public Integer code;

	@Schema(
			description = "错误标识",
			example = "INVALID_SIGN",
			allowableValues = {
				"INVALID_JSON",
				"APP_ID_REQUIRED",
				"UNKNOWN_APP",
				"AMBIGUOUS_PLAT_CODE",
				"AMBIGUOUS_BENEFIT_ID",
				"OFFLINE_BENEFIT_NOT_REGISTERED",
				"CALLBACK_IDENTITY_SECRET_NOT_CONFIGURED",
				"INVALID_SIGN",
				"REPLAY_OR_STALE",
				"SHUYUN_OFFLINE_BENEFIT_NOT_ELIGIBLE"
			})
	public String msg;
}