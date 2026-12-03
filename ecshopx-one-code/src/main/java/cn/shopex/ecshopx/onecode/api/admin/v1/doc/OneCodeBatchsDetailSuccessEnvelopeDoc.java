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
 * 仅 OpenAPI 文档；获取物品批次详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * BatchsController.getBatchsDetail）。data 为批次行（**复用 OneCodeBatchsListRow**，恒 10 键；BatchsRowMapSupport.toBatchRowMap）。
 * 服务（BatchsDetailService.getDetail:34-44）：selectById 查无 → 422「数据不存在」；
 * company_id 不符 → ResourceException(「获取物品批次信息有误，请确认物品批次ID.」, 422)（显式嵌入 422）。
 * path 校验失败 → 422「获取物品详情出错.」（统一文案，逐字段 errors 收集后丢弃）。
 * 副作用：无（只读；**无操作日志**）。@Activated(routeAlias="onecode.batchs.detail")。
 */
@Schema(name = "OneCodeBatchsDetailSuccessEnvelope")
public class OneCodeBatchsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "批次行（恒 10 键，复用列表行结构）")
	public OneCodeBatchsListRowDoc data;
}