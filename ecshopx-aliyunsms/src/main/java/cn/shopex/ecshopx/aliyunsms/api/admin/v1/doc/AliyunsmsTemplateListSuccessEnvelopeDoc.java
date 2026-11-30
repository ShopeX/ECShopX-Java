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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；模板列表成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AliyunsmsTemplateListService.getList}：data 固定 total_count + list；
 * 行 11 键 created 倒序；page≤0 时全量不分页；scene_name 为派生显示值）。
 */
@Schema(name = "AliyunsmsTemplateListSuccessEnvelope")
public class AliyunsmsTemplateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果")
	public AliyunsmsTemplateListDataDoc data;

	@Schema(name = "AliyunsmsTemplateListData")
	public static class AliyunsmsTemplateListDataDoc {

		@Schema(description = "匹配总数（count 查询）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = AliyunsmsTemplateListRowDoc.class),
				arraySchema = @Schema(description = "模板列表（created 倒序；page≤0 时全量）；无匹配为 []"))
		public List<AliyunsmsTemplateListRowDoc> list;
	}

	/** 模板列表行（11 键）。 */
	@Schema(name = "AliyunsmsTemplateListRow", description = "模板列表行（11 键，含派生 scene_name）")
	public static class AliyunsmsTemplateListRowDoc {

		@Schema(description = "模板 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "模板名称", nullable = true, example = "注册验证码模板")
		public String template_name;

		@Schema(description = "阿里云模板 code", nullable = true, example = "SMS_123456")
		public String template_code;

		@Schema(description = "模板内容", nullable = true, example = "验证码：${code}，30分钟内有效，如非本人操作请忽略！")
		public String template_content;

		@Schema(description = "短信场景 id（0=未分配）", nullable = true, example = "1")
		public Integer scene_id;

		@Schema(description = "模板类型（库值字符串）：0 验证码 / 1 短信通知 / 2 推广短信", nullable = true, example = "0")
		public String template_type;

		@Schema(description = "审核状态：0 审核中 / 1 审核通过 / 2 审核失败", nullable = true, example = "1")
		public String status;

		@Schema(description = "审核备注（列表原样含空串）", nullable = true)
		public String reason;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "场景名称（scene_id=0 固定「未分配场景」；查无空串）", example = "短信验证码")
		public String scene_name;
	}
}
