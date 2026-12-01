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
 * 仅 OpenAPI 文档；删除商品响应数据成功信封（标准 ApiResult，ItemsController.deleteItemsResponseData）。
 * data 固定 {status:true}。固定平台删除（PlatformItemsDeleteService.deletePlatformItems，无 supplier 分支、无前置门）。
 * 副作用（事务）：删除 items（多规格按 default_item_id 删全部 SKU）+ Redis 库存键/属性关系/分类关系/
 * 内容标签(services)/店铺商品/会员价/条码/操作员购物车；搜索索引删除扇出；提交后派发 item delete 事件；
 * 写操作员日志（operator_name=删除商品）；类级 @ShopLog 于非 GET 完成后另写一条操作员日志。
 */
@Schema(name = "GoodsItemsDeleteResponseSuccessEnvelope")
public class GoodsItemsDeleteResponseSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public GoodsItemsDeleteResponseSuccessDataDoc data;

	@Schema(name = "GoodsItemsDeleteResponseSuccessData")
	public static class GoodsItemsDeleteResponseSuccessDataDoc {

		@Schema(description = "固定 true（删除成功）", example = "true")
		public Boolean status;
	}
}