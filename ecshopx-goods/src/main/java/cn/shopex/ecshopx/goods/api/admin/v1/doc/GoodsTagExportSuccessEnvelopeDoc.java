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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导出标签成功信封（**标准 ApiResult**，ExportItemsController.exportItemsTagData）。
 * **data 双形态**：category 分类树/tag_id 标签关联/item_bn 货号条码模糊命中为空 → {list:[],total_count:0}（EmptyList）；
 * 否则派发异步导出任务 → {status:true}。
 * 证据：{@code ExportItemsTagDataOrchestratorService.submitOrEmptyList} → {@code ExportItemsTagDataExportFileJobDispatchPublisherImpl}
 * → DispatchFacade.dispatchJob(EXPORT_FILE_JOB_EXPORT_ITEMS_TAG_DATA,
 * {type=TYPE_NORMAL_ITEMS_TAG,company_id,operator_id,operator_type,merchant_id,filter=解析后参数},
 * local profile SYNC，否则 ASYNC/REDIS/slow 队列/平台默认重试)；merchant 操作员 params 附 merchant_id。
 * 文件异步生成；本端点无同步写库；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsTagExportSuccessEnvelope")
public class GoodsTagExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "导出结果（双形态：任务已派发 {status:true}；category/tag_id/item_bn 无命中 {list:[],total_count:0}）",
			oneOf = {
				GoodsTagExportEnqueuedDoc.class,
				GoodsTagExportEmptyDoc.class
			})
	public Object data;

	@Schema(name = "GoodsTagExportEnqueued", description = "异步导出任务已派发")
	public static class GoodsTagExportEnqueuedDoc {

		@Schema(description = "固定 true（任务已派发，文件异步生成）", example = "true")
		public Boolean status;
	}

	@Schema(name = "GoodsTagExportEmpty", description = "过滤无命中（空列表形态）")
	public static class GoodsTagExportEmptyDoc {

		@Schema(description = "恒空数组 []", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 0", example = "0")
		public Integer total_count;
	}
}