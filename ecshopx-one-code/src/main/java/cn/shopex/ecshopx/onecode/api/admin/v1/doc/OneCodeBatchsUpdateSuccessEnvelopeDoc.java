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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新物品批次成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * BatchsController.updateBatchs:1104）。data 为**更新后重载**的批次行（复用 OneCodeBatchsListRow，恒 10 键；
 * BatchsRowMapSupport.toBatchRowMap；show_trace/trace_info 反映库内实际值）。
 * 服务（@Transactional rollbackFor=Exception，BatchsUpdateService.updateBatchs:37-84）：selectById 查无 → 422「数据不存在」；
 * company 不符 → 422「请确认您的物品批次信息后再提交.」；UPDATE thing_id/batch_number/batch_name/batch_quantity/updated
 * （+show_trace=true 仅有效真值；+trace_info 仅键存在且有效值）WHERE batch_id AND company_id，0 行 → 422「未查询到更新数据」；重载查无同文案。
 * 副作用：上述 UPDATE + 操作日志 addLogs（log_type=operator；异常吞掉）。
 * @Activated(routeAlias="onecode.batchs.update")。
 */
@Schema(name = "OneCodeBatchsUpdateSuccessEnvelope")
public class OneCodeBatchsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后重载的批次行（恒 10 键，复用列表行结构）")
	public OneCodeBatchsListRowDoc data;
}