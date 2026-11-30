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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取协议信息成功信封，对应
 * {@code ApiResult.ok(ShopProtocolSetService.get(companyId, type, countryCode))}。
 * 证据：{@code ShopProtocolSetService.get}（:104-141）：
 * type trim 非空 → 单类型模式（仅请求类型键，Redis hash field 缺失时从 protocol_update_log
 * 最新行回填，_draft/member_logout_config 不回填）；否则全量模式（hash entries，空则按类型回填 DB）。
 * 每键值 = parseMainProtocolJson（存储 JSON 对象透传；空白/损坏/非对象 → 空对象，:311-323）
 * + applyDefaultProtocolTitle（title 缺失/空白按类型补默认，:325-330）
 * + attachDraftSubstructure（**draft 恒有**：type_draft 字段数组/对象透传，缺失/空白/标量/损坏 → []，:332-352）。
 * 写侧固定键证据：buildUpdateData（:449-476）、persistHashField digest（:478-484）、
 * buildProtocolMapFromLog（:251-267）。读路径无 422；Redis/DB 异常未捕获 → 500。
 */
@Schema(name = "CompanysShopProtocolGetSuccessEnvelope")
public class CompanysShopProtocolGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "协议信息（键为协议类型，运行时决定，CompanysShopProtocolGetData）")
	public CompanysShopProtocolGetDataDoc data;

	@Schema(
			name = "CompanysShopProtocolGetData",
			description = "键为协议类型（运行时决定）：单类型模式恒含请求的 type 键（未设置时值仅 title 默认 + draft:[]）；"
					+ "全量模式 = 存储 hash 全部字段（可含 *_draft 与遗留键）。下列 8 键为写侧证实的可能键，"
					+ "均非恒有；任意其他类型键亦可出现（type 入参不校验枚举）")
	public static class CompanysShopProtocolGetDataDoc {

		@Schema(description = "注册协议（title 缺省「注册协议」）")
		public CompanysShopProtocolRowDoc member_register;

		@Schema(description = "隐私政策（title 缺省「隐私政策」）")
		public CompanysShopProtocolRowDoc privacy;

		@Schema(description = "注销协议（title 缺省「注销协议」；写侧校验更新/生效日期）")
		public CompanysShopProtocolRowDoc member_logout;

		@Schema(description = "注销提示配置（title 缺省「订单完成之前，无法注销会员。如有疑问，请联系客服」；"
				+ "仅 type/title/new_rights + draft，无 content/日期/update_time/digest）")
		public CompanysShopProtocolRowDoc member_logout_config;

		@Schema(description = "注册协议草稿（全量模式可出现；行内 type 仍为 member_register，无 digest）")
		public CompanysShopProtocolRowDoc member_register_draft;

		@Schema(description = "隐私政策草稿（全量模式可出现；行内 type 仍为 privacy，无 digest）")
		public CompanysShopProtocolRowDoc privacy_draft;

		@Schema(description = "注销协议草稿（全量模式可出现；行内 type 仍为 member_logout，无 digest）")
		public CompanysShopProtocolRowDoc member_logout_draft;

		@Schema(description = "注销提示配置草稿（全量模式可出现；行内 type 仍为 member_logout_config）")
		public CompanysShopProtocolRowDoc member_logout_config_draft;
	}

	@Schema(
			name = "CompanysShopProtocolRow",
			description = "单类型协议行（存储 JSON 对象透传 + title 默认补齐 + draft 恒有；"
					+ "各键是否出现随类型/写入路径：member_logout_config 仅 type/title/new_rights；"
					+ "digest 仅非草稿且非 member_logout_config；损坏/空白存储 → 仅 title 默认 + draft:[]）")
	public static class CompanysShopProtocolRowDoc {

		@Schema(description = "协议类型（写侧 baseType；DB 回填为日志 type trim）", example = "member_register")
		public String type;

		@Schema(
				description = "协议标题（缺失/空白按类型补默认：member_register 注册协议 / privacy 隐私政策 /"
						+ " member_logout 注销协议 / member_logout_config 订单完成之前，无法注销会员。如有疑问，请联系客服 /"
						+ " 其他类型空串）",
				example = "注册协议")
		public String title;

		@Schema(description = "协议正文 HTML（写侧 String.valueOf 透传，缺省空串；member_logout_config 无此键）",
				example = "<p>注册协议内容</p>")
		public String content;

		@Schema(description = "更新日期（yyyy-MM-dd 或空串；DB 回填恒空串；member_logout_config 无此键）",
				example = "2026-01-01")
		public String update_date;

		@Schema(description = "生效日期（yyyy-MM-dd 或空串；DB 回填恒空串；member_logout_config 无此键）",
				example = "2026-01-01")
		public String take_effect_date;

		@Schema(description = "更新时间（Unix 秒；写侧当前时间；DB 回填 updated??created??0；"
				+ "member_logout_config 无此键）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "内容摘要（content 的 MD5 32 位 hex；仅非草稿且非 member_logout_config 写入；"
				+ "DB 回填取日志 digest 或重算）", example = "d41d8cd98f00b204e9800998ecf8427e")
		public String digest;

		@Schema(description = "注销新权益开关（**仅 member_logout_config**；String.valueOf 透传，缺省 \"0\"）",
				example = "0")
		public String new_rights;

		@Schema(
				description = "草稿（**恒有**：type_draft 字段为对象 → 草稿行透传；为数组 → 数组透传（防御分支）；"
						+ "缺失/空白/标量/损坏 → []）",
				oneOf = {CompanysShopProtocolDraftDoc.class, CompanysShopProtocolEmptyArrayDoc.class})
		public Object draft;
	}

	@Schema(
			name = "CompanysShopProtocolDraft",
			description = "草稿行（写侧 buildUpdateData 产物：恒 6 键，无 digest/new_rights/draft；"
					+ "遗留存储可含其余键，透传）")
	public static class CompanysShopProtocolDraftDoc {

		@Schema(description = "协议类型（baseType，不含 _draft 后缀）", example = "member_logout")
		public String type;

		@Schema(description = "草稿标题（String.valueOf 透传，缺省空串）", example = "注销协议")
		public String title;

		@Schema(description = "草稿正文 HTML（缺省空串）", example = "<p>草稿内容</p>")
		public String content;

		@Schema(description = "更新日期（yyyy-MM-dd 或空串）", example = "2026-03-01")
		public String update_date;

		@Schema(description = "生效日期（yyyy-MM-dd 或空串）", example = "2026-03-01")
		public String take_effect_date;

		@Schema(description = "更新时间（Unix 秒，写入时当前时间）", example = "1700003600")
		public Integer update_time;
	}

	@Schema(
			name = "CompanysShopProtocolEmptyArray",
			description = "草稿空数组形态：**恒 []**（type_draft 字段缺失/空白/标量/JSON 损坏，"
					+ "或正式保存时写侧重置为 \"[]\"）")
	public static class CompanysShopProtocolEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}