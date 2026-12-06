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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 信任登录列表成功信封（标准 ApiResult，front TrustLoginController.getTrustLoginList）。
 * 证据：{@code AdminTrustLoginListService.getTrustLoginListForFront}——Redis trustlogin_config_{companyId}
 * merge 默认后 **front 脱敏**（行移除 secret；extra_config 移除 private_key/team_id/key_id），取 version_tag 切片。
 * **data 直接为行数组**（非 {list} 包装）；version_tag 非 standard/touch → []。
 * 行恒 5 键（type/app_id/name/status/extra_config——**无 secret**，区别 admin 6 键行）。
 * 默认模板：standard=[weixin]；touch=[weixin,apple,google,facebook,line]。
 * 副作用：配置 merge 后回写 Redis（空/解析失败时物化默认）。
 */
@Schema(name = "MembersFrontTrustLoginListSuccessEnvelope")
public class MembersFrontTrustLoginListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**data 直接为行数组**（version_tag 切片；未知版本 → []）")
	public List<MembersFrontTrustLoginListRowDoc> data;

	@Schema(name = "MembersFrontTrustLoginListRow", description = "信任登录行（front 脱敏恒 5 键，无 secret）")
	public static class MembersFrontTrustLoginListRowDoc {

		@Schema(description = "登录渠道类型（weixin/apple/google/facebook/line）", example = "weixin")
		public String type;

		@Schema(description = "应用 app_id（缺省 \"\"）", example = "")
		public String app_id;

		@Schema(description = "渠道显示名", example = "微信")
		public String name;

		@Schema(description = "启用状态（缺省字符串 \"false\"；保存后为 boolean）", example = "false")
		public Object status;

		@Schema(description = "扩展配置（JSON 字符串；**front 移除 private_key/team_id/key_id**；空 → \"\"）", example = "")
		public String extra_config;
	}
}
