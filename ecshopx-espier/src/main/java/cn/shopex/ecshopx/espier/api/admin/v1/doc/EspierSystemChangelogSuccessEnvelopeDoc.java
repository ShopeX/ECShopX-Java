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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新日志成功信封（**标准 ApiResult**，UpgradeController.changelog）。
 * **data 为 usercenter docs 接口整个 root 原样透传**（与 agreement 只取 data.agreement 不同），证据：
 * {@code UpgradeAgreementQueryService.changelog}：POST form timestamp+sign 到 {base-uri}/api/usercenter/open/ecx/docs；
 * body 空/非 JSON/root null → []；root 非对象（数组/标量）→ 原样透传；root 为对象且 status 存在且 ≠"success" → []；否则透传整个 root。
 * 已证实固定键：status（代码闸门）；version_url/question_url/versions[].url/versions[].title
 * （消费方证据：ecshopx-admin/src/view/base/index.vue systemChangelog 将 res.data.data 整份赋给 linkList，
 * 模板 openUrl(linkList.version_url)/openUrl(linkList.question_url)/v-for linkList.versions 读 item.url、item.title）。
 * root 可能含其它远端键（本地无消费证据，不列入 schema）；example 中 URL/标题为示意值。
 * @Activated(routeAlias="espier.system.changelog")。
 */
@Schema(name = "EspierSystemChangelogSuccessEnvelope")
public class EspierSystemChangelogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "更新日志（usercenter docs root 透传；远端缺失/解析失败/status≠success → 空数组 []；root 非对象时原样透传数组/标量）",
			oneOf = {
				EspierSystemChangelogRootDoc.class,
				EspierSystemChangelogEmptyDoc.class
			})
	public Object data;

	/** 远端 body 空/非 JSON/root null/status≠success 时 service 返回 Collections.emptyList()，data 为 []。 */
	@Schema(name = "EspierSystemChangelogEmpty", type = "array", description = "空数组 []（远端 body 空/非 JSON/root null/status≠success）")
	public static class EspierSystemChangelogEmptyDoc {
	}

	@Schema(name = "EspierSystemChangelogRoot")
	public static class EspierSystemChangelogRootDoc {

		@Schema(
				description = "远端状态（透传闸门：存在且非 \"success\" 时本接口 data 兜底为 []；缺失/null 不拦截）",
				example = "success")
		public String status;

		@Schema(description = "产品动态「更多」/升级弹窗链接（前端 openUrl）", example = "https://example.com/versions")
		public String version_url;

		@Schema(description = "操作手册「更多」链接（前端 openUrl）", example = "https://example.com/manual")
		public String question_url;

		@ArraySchema(
				schema = @Schema(implementation = EspierSystemChangelogVersionDoc.class),
				arraySchema = @Schema(description = "更新日志条目列表（前端 v-for 渲染，首条标 NEW）"))
		public List<EspierSystemChangelogVersionDoc> versions;
	}

	@Schema(name = "EspierSystemChangelogVersion")
	public static class EspierSystemChangelogVersionDoc {

		@Schema(description = "更新日志标题（前端展示文本）", example = "V5.8.1 更新说明")
		public String title;

		@Schema(description = "更新日志链接（前端 openUrl）", example = "https://example.com/versions/5.8.1")
		public String url;
	}
}