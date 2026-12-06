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

/**
 * 仅 OpenAPI 文档；H5 注册协议成功信封（标准 ApiResult，front MembersController.getRegAgreementSetting，@FrontNoAuth 公开）。
 * 证据：WxappMemberRegAgreementService.getRegAgreementSetting → ShopProtocolSetService.get(companyId,member_register,country_code)
 * 取内层 map 的 type/title/content 三键 String.valueOf（null → 空串）；**data 恒 3 键**。
 * 来源链：Redis hash companyProtocol[_lang]:sha1(companyId) 字段 member_register → 空时回源 protocol_update_log 最新一条并回写 Redis；
 * 均无 → title 默认「注册协议」（applyDefaultProtocolTitle），type/content 空串。content 为 HTML 富文本。
 */
@Schema(name = "MembersFrontRegAgreementSuccessEnvelope")
public class MembersFrontRegAgreementSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "注册协议（恒 3 键）")
	public MembersFrontRegAgreementDataDoc data;

	@Schema(name = "MembersFrontRegAgreementData")
	public static class MembersFrontRegAgreementDataDoc {

		@Schema(description = "协议类型（存储值；有配置恒 member_register；无配置空串）", example = "member_register")
		public String type;

		@Schema(description = "协议标题（存储值；空白时默认 注册协议）", example = "注册协议")
		public String title;

		@Schema(description = "协议正文（HTML 富文本；无配置空串）", example = "<p>注册协议</p>")
		public String content;
	}
}