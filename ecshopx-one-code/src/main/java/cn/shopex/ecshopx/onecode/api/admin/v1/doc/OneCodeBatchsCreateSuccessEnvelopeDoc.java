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
 * 仅 OpenAPI 文档；添加物品批次成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * BatchsController.createBatchs:181）。data 为新建批次行（**复用 OneCodeBatchsListRow**，恒 10 键；
 * BatchsRowMapSupport.toBatchRowMap；show_trace 恒 true〔域缺省〕；trace_info 未写时 []）。
 * 服务（@Transactional rollbackFor=Exception，BatchsAddService.addBatchs:40-92）：INSERT onecode_batchs；
 * Things selectOne thing_id（**无 company 过滤**）查无 → 422「关联的码类型不存在」；
 * UPDATE things SET batch_total_count+1 / batch_total_quantity+件数 WHERE thing_id AND company_id，0 行 → 422「未查询到更新数据」（回滚）。
 * 副作用：上述 INSERT/UPDATE + 操作日志 addLogs（log_type=operator；异常吞掉）。
 * @Activated(routeAlias="onecode.batchs.create")。
 */
@Schema(name = "OneCodeBatchsCreateSuccessEnvelope")
public class OneCodeBatchsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建批次行（恒 10 键，复用列表行结构）")
	public OneCodeBatchsListRowDoc data;
}