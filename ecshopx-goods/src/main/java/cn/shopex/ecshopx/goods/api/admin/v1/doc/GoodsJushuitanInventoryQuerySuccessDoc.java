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
 * 仅 OpenAPI 文档；聚水潭库存查询成功响应（JushuitanController.queryInventory）。
 * **注意：非标准 ApiResult**——控制器返回 ResponseEntity&lt;Map&gt;，body 固定 {"data":{"status":true}}（无 code/msg 键）。
 * 副作用：按 100/页 item_id 倒序逐页派发 InventoryQueryFromJushuitan 异步任务（聚水潭开放平台库存查询）；
 * 本端点只读选品，不同步返回库存结果；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(
		name = "GoodsJushuitanInventoryQuerySuccess",
		description = "聚水潭库存查询受理成功（固定 {data:{status:true}}，无 code/msg）")
public class GoodsJushuitanInventoryQuerySuccessDoc {

	@Schema(description = "受理结果")
	public GoodsJushuitanInventoryQueryDataDoc data;

	@Schema(name = "GoodsJushuitanInventoryQueryData")
	public static class GoodsJushuitanInventoryQueryDataDoc {

		@Schema(description = "固定 true（异步任务已派发；无匹配商品亦 true）", example = "true")
		public Boolean status;
	}
}