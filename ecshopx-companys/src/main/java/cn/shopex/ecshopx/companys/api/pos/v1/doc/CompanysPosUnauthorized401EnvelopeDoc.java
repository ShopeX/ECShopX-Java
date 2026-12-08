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
 * 仅 OpenAPI 文档；POS 鉴权 **真实 HTTP 401** 信封。
 *
 * <p>类级 {@code @DingoResponse(unauthorized = true, unauthorizedPassMessage = true)} →
 * {@code GlobalExceptionHandler.dingoStyleUnauthorized401(ex.getMessage())}：
 * {@code {"data":{message:业务文案,code:401001,status_code:401}}}，**HTTP 状态 401**。
 *
 * <p>文案走 MessageSource（zh-CN 缺省），登录端点可能的取值：
 * 账号或密码错误 / 账号已禁用 / 账号已离职 / 账号数据异常，请联系管理员 /
 * 门店不存在，无法登录 / 门店已闭店，无法登录 / 门店已撤店，无法登录。
 */
@Schema(
		name = "CompanysPosUnauthorized401Envelope",
		description = "POS 鉴权失败（真实 HTTP 401，Dingo 信封，透传业务文案）")
public class CompanysPosUnauthorized401EnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosUnauthorized401DataDoc data;

	@Schema(name = "CompanysPosUnauthorized401Data")
	public static class CompanysPosUnauthorized401DataDoc {

		@Schema(
				description = "业务文案（随 MessageSource 语言切换；下列为 zh-CN 缺省值）",
				example = "账号或密码错误",
				allowableValues = {
					"账号或密码错误",
					"账号已禁用",
					"账号已离职",
					"账号数据异常，请联系管理员",
					"门店不存在，无法登录",
					"门店已闭店，无法登录",
					"门店已撤店，无法登录"
				})
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（与 HTTP 状态一致）", example = "401")
		public Integer status_code;
	}
}