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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导出商品信息成功信封（**标准 ApiResult**，ExportItemsController.exportItemsData:68-71）。
 * data 双形态：入队成功 → 恒 1 键 status（Boolean true）；
 * **空预览**（category 类目树 item_id 空 / item_bn 预查 default_item_id 空）→ 恒 2 键 list=[]/total_count=0（**不入队**）。
 * 副作用：类目/货号预查 SELECT + 导出任务入队（PointsmallItemsExportFileJob，local SYNC / 否则 ASYNC Redis slow）；
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="pointsmall.goods.export")。
 */
@Schema(name = "PointsmallGoodsExportSuccessEnvelope")
public class PointsmallGoodsExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "导出结果：入队 {status:true} 或空预览 {list:[],total_count:0}",
			oneOf = {
				PointsmallGoodsExportEnqueuedDataDoc.class,
				PointsmallGoodsExportEmptyPreviewDataDoc.class
			})
	public Object data;

	@Schema(name = "PointsmallGoodsExportEnqueuedData", description = "入队结果（恒 1 键）")
	public static class PointsmallGoodsExportEnqueuedDataDoc {

		@Schema(description = "固定布尔 true（导出任务已入队）", example = "true")
		public Boolean status;
	}

	@Schema(name = "PointsmallGoodsExportEmptyPreviewData", description = "空预览（恒 2 键，未入队）")
	public static class PointsmallGoodsExportEmptyPreviewDataDoc {

		@Schema(description = "恒空数组", example = "[]")
		public List<Object> list;

		@Schema(description = "恒整数 0", example = "0")
		public Integer total_count;
	}
}