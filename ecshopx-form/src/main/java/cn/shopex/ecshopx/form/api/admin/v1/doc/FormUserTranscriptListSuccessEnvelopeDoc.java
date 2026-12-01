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

package cn.shopex.ecshopx.form.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取用户成绩单成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * UserTranscriptsController.getUserTranscript）。data 恒 2 键 total_count/list，证据：
 * {@code UserTranscriptListService.list}：过滤键 DSL（列 或 列|操作符）构建 QueryWrapper；
 * COUNT 全量；created 倒序 **LIMIT 1000 硬上限**（total_count 可大于 list 长度）；
 * 行恒 9 键（entityToRow）：record_id/user_id/company_id/shop_id/transcript_id/transcript_name/indicator_details/created/updated；
 * indicator_details 为 JSON 解码值（null → null；空白/解码失败 → 原样字符串）。
 * {@code UserTranscriptListCompanyScope.apply}：剥离客户端 company_id/company_id|* 键，强制 company_id=JWT 值。
 * 副作用：无（只读）。
 * @Activated(routeAlias="usertranscript.list")。
 */
@Schema(name = "FormUserTranscriptListSuccessEnvelope")
public class FormUserTranscriptListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "查询结果（恒 2 键 total_count/list）")
	public FormUserTranscriptListDataDoc data;

	@Schema(name = "FormUserTranscriptListData")
	public static class FormUserTranscriptListDataDoc {

		@Schema(description = "符合过滤条件的记录总数（全量 COUNT，可大于 list 长度——list 硬上限 1000）", example = "2")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = FormUserTranscriptListRowDoc.class),
				arraySchema = @Schema(description = "用户成绩单行数组（created 倒序，最多 1000 行；每行恒 9 键）"))
		public List<FormUserTranscriptListRowDoc> list;
	}

	@Schema(name = "FormUserTranscriptListRow")
	public static class FormUserTranscriptListRowDoc {

		@Schema(description = "记录主键 ID", example = "1")
		public Long record_id;

		@Schema(description = "用户 ID", example = "1001")
		public Long user_id;

		@Schema(description = "公司 ID（强制 JWT 租户）", example = "1")
		public Long company_id;

		@Schema(description = "门店 ID（可空）", nullable = true, example = "0")
		public Long shop_id;

		@Schema(description = "成绩单 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "成绩单名称", example = "期末成绩单")
		public String transcript_name;

		@Schema(
				description = "指标详情（库内 JSON 串解码值；**内部结构由创建端客户端自定义透传**，代码不定义固定键，通常为数组；"
						+ "null → null；空白/解码失败 → 原样字符串）",
				nullable = true,
				example = "[]")
		public Object indicator_details;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可空）", nullable = true, example = "1764500000")
		public Integer updated;
	}
}