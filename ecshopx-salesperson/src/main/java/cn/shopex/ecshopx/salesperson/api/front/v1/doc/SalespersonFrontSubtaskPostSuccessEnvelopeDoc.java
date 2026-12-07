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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；提交子任务参数成功信封（**标准 ApiResult**，salesperson front
 * SalespersonTaskController.postSubtask → SalespersonSubtaskPostService.postSubtask）。
 *
 * <p>**data 两种形态，且 status 恒 true**：
 * <ul>
 *   <li>正常 → **只有 1 键 status=true**（已派发 Job）；</li>
 *   <li>**校验失败也返回 status=true**，另加 **input（合并后入参原样回显）** 与
 *       **error**（「参数不正确」或「门店信息获取失败」）——
 *       **失败信息在 data.error，HTTP 与业务码都是成功**。</li>
 * </ul>
 *
 * <p>**副作用**：校验通过才派发导购任务 Job（companyId/subtaskId/shopCode/employeeNumber/itemId/unionId）；
 * 校验失败分支只记日志，不派发、不写库。
 */
@Schema(
		name = "SalespersonFrontSubtaskPostSuccessEnvelope",
		description = "提交子任务成功信封（标准 ApiResult；status 恒 true，失败信息在 data.error）")
public class SalespersonFrontSubtaskPostSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（正常 1 键；校验失败 3 键）")
	public SalespersonFrontSubtaskPostDataDoc data;

	@Schema(name = "SalespersonFrontSubtaskPostData", description = "子任务提交结果（status 恒 true）")
	public static class SalespersonFrontSubtaskPostDataDoc {

		@Schema(description = "**恒布尔 true**（校验失败时同样为 true，需看 error 键）", example = "true")
		public Boolean status;

		@Schema(
				description = "**条件键（仅校验失败）**：合并后的入参原样回显（query + body，body 覆盖同名）",
				example = "{\"subtask_id\":\"0\",\"employee_number\":\"S001\"}")
		public Map<String, Object> input;

		@Schema(
				description = "**条件键（仅校验失败）**：错误文案",
				example = "参数不正确",
				allowableValues = {"参数不正确", "门店信息获取失败"})
		public String error;
	}
}