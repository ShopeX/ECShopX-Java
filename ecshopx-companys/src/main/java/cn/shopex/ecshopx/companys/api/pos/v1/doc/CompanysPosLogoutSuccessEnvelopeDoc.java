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

package cn.shopex.ecshopx.companys.api.pos.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；POS 账号登出成功信封（**标准 ApiResult**，companys pos
 * PosAuthController.logout）。
 *
 * <p>data 恒 **1 键 status**，值恒布尔 **true**（与登录 data.status 的字符串语义不同）。
 *
 * <p>副作用：把当前 token 加入 **POS JWT 黑名单**（TTL 到 exp），后续同 token 请求被过滤器拒绝。
 */
@Schema(
		name = "CompanysPosLogoutSuccessEnvelope",
		description = "POS 登出成功信封（标准 ApiResult；data.status 恒 true）")
public class CompanysPosLogoutSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登出结果（恒 1 键）")
	public CompanysPosLogoutDataDoc data;

	@Schema(name = "CompanysPosLogoutData", description = "登出结果（status）")
	public static class CompanysPosLogoutDataDoc {

		@Schema(description = "登出结果（**恒布尔 true**）", example = "true")
		public Boolean status;
	}
}