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
 * 仅 OpenAPI 文档；**POS JWT 过滤器**直接写出的 401 信封（真实 HTTP 401）。
 *
 * <p>证据：{@code PosJwtAuthenticationFilter.writeUnauthorized} 自行序列化
 * {@code {"data":{message,status_code:401}}} —— **没有 code 字段**，
 * 与 GlobalExceptionHandler 的 401（含 code 401001）不同。
 *
 * <p>触发：路径不在 POS 白名单 / token 已在黑名单 / 签名或 exp 校验失败 /
 * token_kind 与 iss 均不匹配 / 会话校验（账号存在、status=enabled、
 * claims 的 status/distributor_id/role 与库一致）不通过。
 * 文案多为「登录验证错误」，会话校验失败时取 MessageSource 文案。
 */
@Schema(
		name = "CompanysPosFilter401Envelope",
		description = "POS JWT 过滤器 401（真实 HTTP 401，data 只有 message/status_code，无 code）")
public class CompanysPosFilter401EnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosFilter401DataDoc data;

	@Schema(name = "CompanysPosFilter401Data")
	public static class CompanysPosFilter401DataDoc {

		@Schema(description = "错误文案（过滤器固定文案或会话校验的 i18n 文案）", example = "登录验证错误")
		public String message;

		@Schema(description = "状态码，固定 401（**无 code 字段**）", example = "401")
		public Integer status_code;
	}
}