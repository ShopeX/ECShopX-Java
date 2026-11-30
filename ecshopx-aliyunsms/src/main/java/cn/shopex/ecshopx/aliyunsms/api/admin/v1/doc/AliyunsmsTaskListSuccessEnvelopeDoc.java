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
 * 仅 OpenAPI 文档；群发任务列表成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AliyunsmsTaskListService.getList}：data 固定 total_count + list；
 * 行 8 键 created 倒序；page≤0 时全量不分页）。
 */
@Schema(name = "AliyunsmsTaskListSuccessEnvelope")
public class AliyunsmsTaskListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果")
	public AliyunsmsTaskListDataDoc data;

	@Schema(name = "AliyunsmsTaskListData")
	public static class AliyunsmsTaskListDataDoc {

		@Schema(description = "匹配总数（count 查询）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = AliyunsmsTaskListRowDoc.class),
				arraySchema = @Schema(description = "任务列表（created 倒序；page≤0 时全量）；无匹配为 []"))
		public List<AliyunsmsTaskListRowDoc> list;
	}

	/** 群发任务列表行（8 键）。 */
	@Schema(name = "AliyunsmsTaskListRow", description = "群发任务列表行（8 键）")
	public static class AliyunsmsTaskListRowDoc {

		@Schema(description = "任务 id", example = "1")
		public Long id;

		@Schema(description = "任务名称", nullable = true, example = "会员日推广")
		public String task_name;

		@Schema(description = "模板名称快照", nullable = true)
		public String template_name;

		@Schema(description = "发送时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer send_at;

		@Schema(description = "号码数量（null → 0）", example = "2")
		public Integer total_num;

		@Schema(description = "失败号码数量（null → 0）", example = "0")
		public Integer failed_num;

		@Schema(description = "发送状态：1 等待中 / 2 发送成功 / 3 发送失败 / 4 已撤销", nullable = true, example = "1")
		public String status;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;
	}
}
