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
 * 仅 OpenAPI 文档；操作日志成功信封，对应
 * {@code ApiResult.ok(OperatorLogsQueryService.getCompanysLogs(...))}：
 * data={total_count,list:[行 8 固定键 + 条件 username]}；created 倒序；
 * merchant 类型 JWT 按 merchant_id 过滤（无 merchant_id 时仅 merchant_id IS NULL 行）。
 */
@Schema(name = "CompanysOperatorLogsSuccessEnvelope")
public class CompanysOperatorLogsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CompanysOperatorLogsDataDoc data;

	@Schema(name = "CompanysOperatorLogsData")
	public static class CompanysOperatorLogsDataDoc {

		@Schema(description = "匹配总数（分页 COUNT，不受页码影响）", example = "42")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CompanysOperatorLogsRowDoc.class),
				arraySchema = @Schema(description = "日志行（8 固定键 + 条件 username；created 倒序；无匹配为 []）"))
		public List<CompanysOperatorLogsRowDoc> list;
	}

	/**
	 * 行字段证据：{@code OperatorLogsQueryService.getCompanysLogs}（8 固定键）+
	 * username 条件键（operators.getInfo 命中才写：admin→「超级管理员」；staff→员工 username 缺省空串；
	 * merchant→商户名或「超级管理员」；其他→operators.username 缺省空串）。列语义见 {@code OperatorLogs} 实体。
	 */
	@Schema(name = "CompanysOperatorLogsRow", description = "操作日志行（8 固定键 + 条件 username）")
	public static class CompanysOperatorLogsRowDoc {

		@Schema(description = "日志 id", example = "100")
		public Long log_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "操作者 id（int）", example = "3")
		public Integer operator_id;

		@Schema(description = "IP 地址", nullable = true, example = "192.168.1.10")
		public String ip;

		@Schema(description = "操作内容（写入时的日志文案）", nullable = true, example = "更新文章")
		public String operator_name;

		@Schema(description = "操作时间（Unix 秒；倒序优先）", nullable = true, example = "1700086400")
		public Integer created;

		@Schema(description = "操作日志类型（库默认 operator）", nullable = true, example = "operator")
		public String log_type;

		@Schema(description = "商户 id（库默认 0；null 表示无商户归属）", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(
				description = "操作者显示名（**条件键**：按 operator_id 查到账号才出现；admin→「超级管理员」；"
						+ "staff→员工 username（查无空串）；merchant→JWT 带 merchant_id 时「超级管理员」、"
						+ "否则按账号 merchant_id 查商户名（无效/查无空串）；其他类型→账号 username（null 空串））",
				example = "张三")
		public String username;
	}
}