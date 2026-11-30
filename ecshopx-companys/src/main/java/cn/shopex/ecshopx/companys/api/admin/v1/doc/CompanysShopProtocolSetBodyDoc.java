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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新协议信息请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ProtocolController.set}（query/form 参数首值并入、body 覆盖）→
 * {@code ShopProtocolSetService.set}（:76-102）：仅读 country_code 与 data 两键，其余键忽略。
 * country_code：null/空白(trim) → zh-CN，否则 String.valueOf trim。
 * data：parseAndValidateData（:354-369）**必填非空数组**，元素为对象或 JSON 对象字符串
 * （其他类型/非对象/解析失败 → 协议格式有误！）；每行 type 必填非空白（协议类型必填！）。
 * member_logout 行含 update_date/take_effect_date 键时走日期校验（:395-436）：
 * null/""/"0" 归当天；非 ISO 日期 → 协议格式有误！；生效&lt;更新 → 更新日期不能大于生效日期；
 * 更新&lt;当天 → 更新日期不能小于当前日期；生效&lt;当天 → 生效日期不能小于当前日期。
 * save_type trim == "draft" → 草稿保存（type_draft 字段，无 digest/日志）；
 * 否则正式保存（重置 type_draft 为 "[]"，写 digest，digest 变化时插 protocol_update_log）。
 */
@Schema(
		name = "CompanysShopProtocolSetBody",
		description = "更新协议信息请求体（仅 country_code/data 生效，其余键忽略；"
				+ "query/form 与 body 同名键 body 优先）")
public class CompanysShopProtocolSetBodyDoc {

	@Schema(
			description = "语言标签（可选；null/空白回落 zh-CN，否则 String.valueOf trim；"
					+ "小写去连字符作 Redis 语言键：zhcn → companyProtocol，其他 → companyProtocol_{lang}）",
			example = "zh-CN")
	public Object country_code;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			arraySchema =
					@Schema(
							description = "协议行数组（**必填非空**：缺失/null/非数组/空数组 → 协议格式有误！；"
									+ "元素可为对象或 JSON 对象字符串，其他类型 → 协议格式有误！）",
							requiredMode = Schema.RequiredMode.REQUIRED),
			schema = @Schema(implementation = CompanysShopProtocolSetRowDoc.class))
	public List<Object> data;

	@Schema(
			name = "CompanysShopProtocolSetRow",
			description = "单行协议（type 必填非空白；其余键 String.valueOf 透传存储；"
					+ "member_logout_config 仅写 type/title/new_rights；其他类型写 type/title/content/"
					+ "update_date/take_effect_date/update_time(服务端当前时间)；行内其余键忽略）")
	public static class CompanysShopProtocolSetRowDoc {

		@Schema(
				description = "协议类型（**必填非空白**，不校验枚举；已知 member_register/privacy/member_logout/"
						+ "member_logout_config；trim 后作存储字段名）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "member_register")
		public Object type;

		@Schema(description = "协议标题（可选；String.valueOf 透传，缺省空串；读侧空白时按类型补默认）",
				example = "注册协议")
		public Object title;

		@Schema(description = "协议正文 HTML（可选；String.valueOf 透传，缺省空串；member_logout_config 忽略此键；"
				+ "正式保存时据此计算 MD5 digest）", example = "<p>注册协议内容</p>")
		public Object content;

		@Schema(description = "更新日期（可选；yyyy-MM-dd；member_logout 行：null/\"\"/\"0\" 归当天，"
				+ "不得早于当天且不晚于生效日期；其他类型原样透传）", example = "2026-01-01")
		public Object update_date;

		@Schema(description = "生效日期（可选；yyyy-MM-dd；member_logout 行：null/\"\"/\"0\" 归当天，"
				+ "不得早于当天且不早于更新日期；其他类型原样透传）", example = "2026-01-01")
		public Object take_effect_date;

		@Schema(description = "注销新权益开关（**仅 member_logout_config 生效**；String.valueOf 透传，缺省 \"0\"）",
				example = "0")
		public Object new_rights;

		@Schema(description = "保存模式（可选；trim 后等于 \"draft\" → 草稿保存（不写 digest/日志）；"
				+ "其他值/缺失 → 正式保存（重置草稿为 []））", example = "draft")
		public Object save_type;
	}
}