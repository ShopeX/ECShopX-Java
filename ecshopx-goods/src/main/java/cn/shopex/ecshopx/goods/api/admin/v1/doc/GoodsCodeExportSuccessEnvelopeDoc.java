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
 * 仅 OpenAPI 文档；导出商品码成功信封（**标准 ApiResult**，ItemsController 系 ExportItemsController.exportItemsCodeData）。
 * **data 双形态**：item_bn 模糊命中为空 → {list:[],total_count:0}（EmptyItemBnList）；
 * 否则派发异步导出任务（ExportItemsCodeDataExportFileJobDispatchPublisher）→ {status:true}。
 * export_type=wxa 时 params 附 wxaappid（yykweishop 授权 appid）；is_default/is_default_true 恒 true。
 * @Activated(routeAlias="goods.tag.export"，与 /tag/export 共用别名)。
 */
@Schema(name = "GoodsCodeExportSuccessEnvelope")
public class GoodsCodeExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "导出结果（双形态：任务已派发 {status:true}；item_bn 无命中 {list:[],total_count:0}）",
			oneOf = {
				GoodsCodeExportEnqueuedDoc.class,
				GoodsCodeExportEmptyDoc.class
			})
	public Object data;

	@Schema(name = "GoodsCodeExportEnqueued", description = "异步导出任务已派发")
	public static class GoodsCodeExportEnqueuedDoc {

		@Schema(description = "固定 true（任务已派发，文件异步生成）", example = "true")
		public Boolean status;
	}

	@Schema(name = "GoodsCodeExportEmpty", description = "item_bn 无命中（空列表形态）")
	public static class GoodsCodeExportEmptyDoc {

		@Schema(description = "恒空数组 []", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 0", example = "0")
		public Integer total_count;
	}
}