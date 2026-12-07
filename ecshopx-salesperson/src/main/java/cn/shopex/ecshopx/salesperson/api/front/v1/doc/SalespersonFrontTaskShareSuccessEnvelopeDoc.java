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

/**
 * 仅 OpenAPI 文档；完成导购分享任务成功信封（**标准 ApiResult**，salesperson front
 * SalespersonTaskController.share → SalespersonTaskShareService.share）。
 *
 * <p>data 恒 **1 键 status（布尔）**：
 * <ul>
 *   <li>**false（不报错）** —— salesperson_id 取前导数字后 ≤0、导购无 distributor 关联行、
 *       或该店铺当前无进行中的分享任务（type=1）；</li>
 *   <li>true —— 已 upsert 任务记录并写入分享日志。</li>
 * </ul>
 *
 * <p>**副作用（@Transactional rollbackFor=Exception）**：upsert salesperson_task_record +
 * INSERT salesperson_task_record_logs（remark 为 {user_id,type,id} JSON）；
 * **afterCommit 异步派发任务进度通知 Job**。写库异常 → 422「任务记录保存失败」并回滚。
 */
@Schema(
		name = "SalespersonFrontTaskShareSuccessEnvelope",
		description = "完成导购分享任务成功信封（标准 ApiResult；data 恒 status，无进行中任务时为 false）")
public class SalespersonFrontTaskShareSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public SalespersonFrontTaskShareDataDoc data;

	@Schema(name = "SalespersonFrontTaskShareData")
	public static class SalespersonFrontTaskShareDataDoc {

		@Schema(
				description = "是否记录成功：**导购 ID ≤0 / 无 distributor 关联 / 无进行中分享任务 → false（不报错）**",
				example = "true")
		public Boolean status;
	}
}