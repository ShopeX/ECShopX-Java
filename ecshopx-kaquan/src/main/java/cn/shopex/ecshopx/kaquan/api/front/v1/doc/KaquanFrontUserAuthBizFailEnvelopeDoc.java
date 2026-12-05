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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 用户卡券会话/公司校验失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController 共用私有校验）：
 * readH5ClaimsOrThrow / parsePositiveUserIdFromClaimsOrThrow / parsePositiveCompanyIdFromRequestOrThrow
 * → ResourceException「删除卡券失败，信息有误」（MSG_REMOVE_AUTH_INVALID，源码原文，多个端点共用）；
 * 各端点专属业务失败文案见各自 BizFail 信封。均经 GlobalExceptionHandler DINGO 分支。
 */
@Schema(
		name = "KaquanFrontUserAuthBizFailEnvelope",
		description = "会话/公司校验失败包装信封（HTTP 200，data.status_code=422；删除卡券失败，信息有误）")
public class KaquanFrontUserAuthBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontUserAuthBizFailDataDoc data;

	@Schema(name = "KaquanFrontUserAuthBizFailData")
	public static class KaquanFrontUserAuthBizFailDataDoc {

		@Schema(description = "错误文案，固定：删除卡券失败，信息有误（claims 缺失/user_id 非正/company 属性缺陷共用）", example = "删除卡券失败，信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}