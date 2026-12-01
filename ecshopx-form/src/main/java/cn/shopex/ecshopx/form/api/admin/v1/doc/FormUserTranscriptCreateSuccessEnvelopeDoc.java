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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建用户成绩单成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * UserTranscriptsController.createUserTranscript）。data 恒 7 键，证据：{@code UserTranscriptCreateService.create}（@Transactional）：
 * record_id/user_id/company_id/shop_id/transcript_id/transcript_name/indicator_details（JSON 解码值）。
 * **响应不含 created/updated**（与列表行 9 键不同）；shop_id 未传 → null。
 * @Activated(routeAlias="usertranscript.create")。
 */
@Schema(name = "FormUserTranscriptCreateSuccessEnvelope")
public class FormUserTranscriptCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建用户成绩单记录（恒 7 键，无 created/updated）")
	public FormUserTranscriptCreateDataDoc data;

	@Schema(name = "FormUserTranscriptCreateData")
	public static class FormUserTranscriptCreateDataDoc {

		@Schema(description = "记录主键 ID（自增）", example = "1")
		public Long record_id;

		@Schema(description = "用户 ID", example = "1001")
		public Long user_id;

		@Schema(description = "公司 ID（来自 JWT）", example = "1")
		public Long company_id;

		@Schema(description = "门店 ID（未传 → null）", nullable = true, example = "0")
		public Long shop_id;

		@Schema(description = "成绩单 ID", example = "1")
		public Long transcript_id;

		@Schema(description = "成绩单名称", example = "期末成绩单")
		public String transcript_name;

		@Schema(
				description = "指标详情（JSON 解码值；内部结构客户端自定义；null → null；空白/解码失败 → 原样字符串）",
				nullable = true,
				example = "[]")
		public Object indicator_details;
	}
}