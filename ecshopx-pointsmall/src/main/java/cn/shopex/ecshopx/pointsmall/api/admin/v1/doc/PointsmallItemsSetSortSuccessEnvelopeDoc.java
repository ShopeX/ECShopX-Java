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

/**
 * 仅 OpenAPI 文档；更新商品排序成功信封（**标准 ApiResult**，ItemsController.setItemsSort:1322）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用：UPDATE pointsmall_items SET sort/updated（item_id）；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="pointsmall.goods.items.sort")。
 */
@Schema(name = "PointsmallItemsSetSortSuccessEnvelope")
public class PointsmallItemsSetSortSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public PointsmallItemsSetSortDataDoc data;

	@Schema(name = "PointsmallItemsSetSortData")
	public static class PointsmallItemsSetSortDataDoc {

		@Schema(description = "固定布尔 true（排序已更新）", example = "true")
		public Boolean status;
	}
}