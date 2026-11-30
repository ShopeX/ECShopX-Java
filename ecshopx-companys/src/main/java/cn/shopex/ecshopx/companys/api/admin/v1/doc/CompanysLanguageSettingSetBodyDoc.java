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
import java.util.List;

/**
 * 仅 OpenAPI 文档；保存语言设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setLanguageSetting}（query + body 合并）→
 * {@code LanguageSettingRedisService.saveSetting}：空体「语言标识无效」；version 乐观锁（已保存过必传且匹配）；
 * defaultLanguage 必填 canonical/别名；languages 必填且须恰好覆盖 6 种固定语言各一次。
 */
@Schema(
		name = "CompanysLanguageSettingSetBody",
		description = "保存语言设置请求体（defaultLanguage/languages 必填；version 已保存过必传；空体报「语言标识无效」）")
public class CompanysLanguageSettingSetBodyDoc {

	@Schema(
			description = "乐观锁版本（条件必填：已保存过[GET version>0]必传且须等于当前版本，否则「配置已被他人修改，请刷新后重试」422；"
					+ "未保存过可省略，传 >0 且不等于 0 亦冲突；非数字解析为 -1）",
			example = "1")
	public Object version;

	@Schema(
			description = "默认语言（必填；空白「请选择默认语言后再保存」422；canonical 或别名[en/en-us→en-CN 等]归一后"
					+ "须属 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，否则「语言标识无效」422；且必须是已开启语言）",
			example = "zh-CN", requiredMode = Schema.RequiredMode.REQUIRED)
	public String defaultLanguage;

	@Schema(
			description = "语言开关数组（必填；非数组/元素非对象/code 空白/非 canonical/重复/未恰好覆盖 6 种固定语言"
					+ "均「语言标识无效」422；enabled 归一：Boolean true 或 trim 小写 \"true\"/\"1\" → true，其余 false；"
					+ "全禁用「至少开启一种语言后才能保存」422；默认语言未开启「默认语言必须是已开启语言」422；"
					+ "开启但部署不支持「当前部署不支持该语言」422）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<CompanysLanguageSettingSetItemDoc> languages;

	@Schema(name = "CompanysLanguageSettingSetItem")
	public static class CompanysLanguageSettingSetItemDoc {

		@Schema(description = "语言 canonical code 或别名（6 种各须出现一次）", example = "zh-CN",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public String code;

		@Schema(description = "是否启用（Boolean true 或 \"true\"/\"1\"[trim 小写] → true，其余含缺失 false）", example = "true")
		public Object enabled;
	}
}