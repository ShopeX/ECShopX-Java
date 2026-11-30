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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存邮件配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveMailSetting}（query 首个非空白值 + body 覆盖）→
 * {@code validateAndBuildMailConfig}（7 键白名单：port/relay/sender/user 必填 trim 非空、
 * sender 经 InternetAddress.validate；password 空沿用已有明文、非空先解密失败按新明文；
 * 两域名可选、缺省沿用已有值，trim 去 \r\n 截断 512）→
 * {@code MailSettingRedisService.saveMailSetting}（仅写此 7 键，其余键忽略）。
 */
@Schema(
		name = "CompanysMailSettingSaveBody",
		description =
				"邮件配置请求体（7 键大写 Redis key 白名单，其余键忽略；值 toString 后 trim。"
						+ "port/relay/sender/user 必填；password 空串沿用已存明文、非空先尝试解密"
						+ "（GET 返回的加密载荷可原样回传）失败视为新明文；两域名可选、缺省沿用已存值）")
public class CompanysMailSettingSaveBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "SMTP 端口（必填：toString+trim 后非空，否则「SMTP端口不能为空」；不校验数值形态）",
			example = "465")
	public Object EMAIL_SMTP_PORT;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "SMTP 服务器地址（必填：trim 后非空，否则「SMTP服务器地址不能为空」）",
			example = "smtp.example.com")
	public Object EMAIL_RELAY_HOST;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发件人邮箱（必填：trim 后非空且经 InternetAddress.validate，"
					+ "否则「发件人邮箱不能为空且格式正确」）",
			example = "noreply@example.com")
	public Object EMAIL_SENDER;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "SMTP 登录账号（必填：trim 后非空，否则「SMTP用户名不能为空」）",
			example = "noreply@example.com")
	public Object EMAIL_USER;

	@Schema(
			description = "SMTP 密码（空串/缺失沿用已存明文；非空先尝试 Laravel 兼容解密——"
					+ "GET 返回的加密载荷可原样回传，解密失败视为新明文；最终为空 →「SMTP密码不能为空」。"
					+ "**明文写入 Redis**）",
			example = "smtp-pass-123")
	public Object EMAIL_PASSWORD;

	@Schema(
			description = "激活邮件 H5 域名（可选：键存在取 String.valueOf（null 归空串），缺省沿用已存值；"
					+ "trim、去 \\r\\n、超 512 字符截断）",
			example = "https://m.example.com")
	public Object EMAIL_ACTIVATION_H5_DOMAIN;

	@Schema(
			description = "激活邮件 PC 域名（可选：键存在取 String.valueOf（null 归空串），缺省沿用已存值；"
					+ "trim、去 \\r\\n、超 512 字符截断）",
			example = "https://www.example.com")
	public Object EMAIL_ACTIVATION_PC_DOMAIN;
}