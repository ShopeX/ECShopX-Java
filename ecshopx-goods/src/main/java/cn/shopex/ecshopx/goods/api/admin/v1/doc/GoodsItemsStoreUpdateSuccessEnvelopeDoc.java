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
 * 仅 OpenAPI 文档；批量库存成功信封（标准 ApiResult，ItemsController.batchUpdateItemStore）。
 * data 固定 {status:true}（无匹配行亦 true）。
 * 副作用（逐行，无批量事务）：平台 UPDATE items.store（is_default=true 按 default_item_id 更新 SPU 全部 SKU，
 * 否则按 item_id；命中后 Redis item_store 覆盖）；supplier 分支 UPDATE supplier_items.store + audit_status=processing + updated
 * （按 item_id 或 default_item_id）+ Redis 供应商库存写入；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsItemsStoreUpdateSuccessEnvelope")
public class GoodsItemsStoreUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果")
	public GoodsItemsStoreUpdateDataDoc data;

	@Schema(name = "GoodsItemsStoreUpdateData")
	public static class GoodsItemsStoreUpdateDataDoc {

		@Schema(description = "固定 true（无匹配行亦 true）", example = "true")
		public Boolean status;
	}
}