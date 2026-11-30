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
 * 仅 OpenAPI 文档；批量更新文章发布状态/排序请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ArticleController.updateArticleStatusOrSort}（query 并入 merged、body 覆盖；仅读 inputdata，
 * 须为 JSON 数组）→ {@code ArticleUpdateService.updateArticleStatusOrSort}（逐行 article_id 必填 +
 * release_status/sort 至少一键；**按 article_id 全局定位，companyId 参数被忽略**）。
 */
@Schema(
		name = "CompanysArticleStatusSortBody",
		description =
				"批量更新请求体（仅 inputdata 一键；须 JSON 数组，query 传入的字符串形态报「文章编辑参数有误」；"
						+ "空数组幂等成功；逐行独立更新，中途失败不回滚已更新行）")
public class CompanysArticleStatusSortBodyDoc {

	@ArraySchema(
			schema = @Schema(implementation = CompanysArticleStatusSortRowDoc.class),
			arraySchema =
					@Schema(
							description = "待更新行数组（缺失/null/非数组/元素非对象均报「文章编辑参数有误」HTTP 200+422；[] 幂等成功）",
							requiredMode = Schema.RequiredMode.REQUIRED))
	public List<CompanysArticleStatusSortRowDoc> inputdata;

	/** 行字段证据：{@code ArticleUpdateService.updateArticleStatusOrSort} + parseArticleIdStrictPositiveIntInRange / parseSortAsIntStrict。 */
	@Schema(name = "CompanysArticleStatusSortRow", description = "批量更新行（article_id 必填 + release_status/sort 至少一键）")
	public static class CompanysArticleStatusSortRowDoc {

		@Schema(
				description = "文章 id（必填：Number/数字字符串，1..int 上限；缺失/null/非数字/≤0/超 int 报「文章编辑参数有误」；"
						+ "查无报「未查询到更新数据」；**仅按 article_id 定位，不校验公司归属**）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "5")
		public Object article_id;

		@Schema(
				description = "发布状态（与 sort 至少传一键且非 null；null/false/数值 0/空白/\"false\"（忽略大小写）→ false"
						+ "（**不清零 release_time**）；其余（含字符串 \"0\"）→ true 且 release_time=当前 Unix 秒）",
				example = "true")
		public Object release_status;

		@Schema(
				description = "排序（与 release_status 至少传一键且非 null；Number 转 int（小数截断）/数字字符串 parseInt；"
						+ "非数字字符串/其他类型报「文章编辑参数有误」；解析后仅 Boolean true/非 0 数值/非 0 数字字符串才写入"
						+ "（0/\"0\"/false 不生效，无法置 0）",
				example = "10")
		public Object sort;
	}
}