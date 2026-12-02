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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；信任登录配置行（恒 6 键）。
 * 证据：{@code TrustLoginDefaultProperties.row}（:69-78，type/app_id/secret/name/status/extra_config）+
 * {@code TrustLoginConfigSupport.mergeTrustLoginConfig}（:59-97，缺 type 行补默认、extra_config 缺省 ""）+
 * {@code sanitizeConfigRow}（:99-119，admin：secret 保留原值；extra_config JSON 解析，private_key → "***"，空 → ""）。
 * 默认模板：standard=[weixin]；touch=[weixin,apple,google,facebook,line]；status 缺省字符串 "false"。
 */
@Schema(name = "MembersTrustLoginListRow")
public class MembersTrustLoginListRowDoc {

	@Schema(description = "登录渠道类型（weixin/apple/google/facebook/line）", example = "weixin")
	public String type;

	@Schema(description = "应用 app_id（缺省 \"\"）", example = "")
	public String app_id;

	@Schema(description = "应用 secret（admin 保留原值；缺省 \"\"）", example = "")
	public String secret;

	@Schema(description = "渠道显示名", example = "微信")
	public String name;

	@Schema(description = "启用状态（缺省字符串 \"false\"；保存后为 boolean）", example = "false")
	public Object status;

	@Schema(description = "扩展配置（JSON 字符串；Apple private_key 脱敏 \"***\"；空 → \"\"）", example = "")
	public String extra_config;
}