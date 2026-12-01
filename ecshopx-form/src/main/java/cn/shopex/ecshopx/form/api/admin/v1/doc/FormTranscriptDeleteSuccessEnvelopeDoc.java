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
 * 仅 OpenAPI 文档；删除成绩单成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * TranscriptsController.deleteTranscript）。data 恒 1 键 status（boolean），证据：
 * {@code TranscriptDeleteService.delete}（@Transactional）：按 company_id + transcript_id 查主行，
 * 不存在 → ResourceException「transcriptId为{X}的成绩单不存在」（200+422）；
 * 先删 transcript_properties 子行再删 transcripts 主行；**status = 子行删除数 &gt; 0**
 * （无考评项目的成绩单删除成功但 status=false，仍 code=200）。
 * @Activated(routeAlias="transcript.delete")。
 */
@Schema(name = "FormTranscriptDeleteSuccessEnvelope")
public class FormTranscriptDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public FormTranscriptDeleteDataDoc data;

	@Schema(name = "FormTranscriptDeleteData")
	public static class FormTranscriptDeleteDataDoc {

		@Schema(
				description = "是否删除了考评项目子行（子行删除数 >0 → true；无子行的成绩单删除成功亦返回 false）",
				example = "true")
		public Boolean status;
	}
}