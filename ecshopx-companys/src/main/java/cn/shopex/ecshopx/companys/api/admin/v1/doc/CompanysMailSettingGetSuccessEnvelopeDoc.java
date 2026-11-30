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
 * 仅 OpenAPI 文档；获取邮件配置成功信封，对应
 * {@code ApiResult.ok(buildMailSettingResponse(MailSettingRedisService.readMailSetting(companyId)))}
 * （MailSettingResponse DTO，@JsonProperty 大写 Redis key）：data 恒 7 键字符串（trim；缺失/null 归空串）。
 * EMAIL_PASSWORD 非空时经 MailSettingPasswordCodec.encryptMailPasswordForApiResponse 加密
 * （Laravel 兼容 AES-CBC 固定 IV + HMAC-SHA256，JSON{iv,value,mac} 外层 Base64；
 * 密钥缺失/加密失败降级返回明文）。
 */
@Schema(name = "CompanysMailSettingGetSuccessEnvelope")
public class CompanysMailSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "邮件配置（恒 7 键大写 Redis key，字符串 trim；未设置/解析或 Redis 异常归 7 空串）")
	public CompanysMailSettingGetDataDoc data;

	@Schema(name = "CompanysMailSettingGetData")
	public static class CompanysMailSettingGetDataDoc {

		@Schema(description = "SMTP 端口（存储值 toString 后 trim；缺失/null 归空串）", example = "465")
		public String EMAIL_SMTP_PORT;

		@Schema(description = "SMTP 服务器地址（trim；缺失/null 归空串）", example = "smtp.example.com")
		public String EMAIL_RELAY_HOST;

		@Schema(description = "发件人地址（trim；缺失/null 归空串）", example = "noreply@example.com")
		public String EMAIL_SENDER;

		@Schema(description = "SMTP 登录账号（trim；缺失/null 归空串）", example = "noreply@example.com")
		public String EMAIL_USER;

		@Schema(
				description = "SMTP 密码（空则空串；非空返回 Laravel 兼容加密载荷：Base64(JSON{iv,value,mac})，"
						+ "AES-CBC 固定 IV + HMAC-SHA256；**密钥缺失（ecshopx.mail.password.app-key）或加密失败降级返回明文**）",
				example =
						"eyJpdiI6IldETjRUWGd6Wkc1dlEzUlRjSEprWVE9PSIsInZhbHVlIjoiYTlRY004TWxIQlB4MjVpRkxrM1ZwUT09IiwibWFjIjoiMjVjM2U4YzhiNmMzNGZmNTk1Y2JjZjM1NTU1MjFiYTc1NWVkMWUyOGUxNTIxNWE1MzExNWZiYTZkMmYzNDM2ZSJ9")
		public String EMAIL_PASSWORD;

		@Schema(description = "激活邮件 H5 域名（trim；缺失/null 归空串）", example = "https://m.example.com")
		public String EMAIL_ACTIVATION_H5_DOMAIN;

		@Schema(description = "激活邮件 PC 域名（trim；缺失/null 归空串）", example = "https://www.example.com")
		public String EMAIL_ACTIVATION_PC_DOMAIN;
	}
}