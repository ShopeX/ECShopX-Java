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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出店铺关联商品列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorController:2150）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorItemsExportOrchestratorImpl.submitExport}）：按 distributor_id + goods_ids/keywords/is_can_sale 构建过滤，
 * 发布异步导出文件任务（{@code DistributorItemsExportFileJobDispatchPublisher}，分页 500）；本端点仅提交任务，文件异步生成。
 */
@Schema(name = "DistributionItemsExportSuccessEnvelope")
public class DistributionItemsExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提交结果（恒 1 键）")
	public DistributionItemsExportDataDoc data;

	@Schema(name = "DistributionItemsExportData")
	public static class DistributionItemsExportDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}