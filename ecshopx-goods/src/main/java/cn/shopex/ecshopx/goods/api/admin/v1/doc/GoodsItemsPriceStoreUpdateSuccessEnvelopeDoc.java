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
 * 仅 OpenAPI 文档；价格库存上下架成功信封（标准 ApiResult，ItemsController.updateItemsPriceStoreStatus）。
 * data 固定 {status:true}（supplier 分支无匹配行 no-op 亦 true）。
 * 副作用：平台 UPDATE items（首个 item_id/goods_id，price/cost_price/market_price/store/rebate/rebate_type/approve_status/is_market/audit_status 列）
 * + item_name/brief/intro 多语言 upsert（item_id 定位时）+ 搜索索引 upsert 扇出；
 * supplier 分支 UPDATE supplier_items（全部匹配行）；仅 is_market/store（及 is_market 联动 approve_status）时不置 is_sync_platform=0；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsItemsPriceStoreUpdateSuccessEnvelope")
public class GoodsItemsPriceStoreUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果")
	public GoodsItemsPriceStoreUpdateDataDoc data;

	@Schema(name = "GoodsItemsPriceStoreUpdateData")
	public static class GoodsItemsPriceStoreUpdateDataDoc {

		@Schema(description = "固定 true（supplier 无匹配行 no-op 亦 true）", example = "true")
		public Boolean status;
	}
}