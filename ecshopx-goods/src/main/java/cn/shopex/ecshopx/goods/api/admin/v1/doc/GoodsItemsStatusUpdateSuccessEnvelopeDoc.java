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

/**
 * 仅 OpenAPI 文档；批量状态成功信封（标准 ApiResult，ItemsController.batchUpdateItemStatus）。
 * data 固定 {status:true}（query 过滤无命中 no-op 亦 true）。
 * 副作用（逐 goods_id，无批量事务）：UPDATE items.approve_status（按 company_id+goods_id，SPU 全部 SKU）
 * + 异步 enqueue ItemBatchEditStatusEventJob（搜索索引等后续处理）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsItemsStatusUpdateSuccessEnvelope")
public class GoodsItemsStatusUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果")
	public GoodsItemsStatusUpdateDataDoc data;

	@Schema(name = "GoodsItemsStatusUpdateData")
	public static class GoodsItemsStatusUpdateDataDoc {

		@Schema(description = "固定 true（query 无命中 no-op 亦 true）", example = "true")
		public Boolean status;
	}
}