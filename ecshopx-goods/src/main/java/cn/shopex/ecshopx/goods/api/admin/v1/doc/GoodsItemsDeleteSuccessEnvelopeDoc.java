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
 * 仅 OpenAPI 文档；删除商品成功信封（标准 ApiResult，ItemsController.deleteItems）。
 * data 固定 {status:true}。副作用（事务）：删除 items（多规格按 default_item_id 删全部 SKU）+ 库存/属性关系/分类关系/
 * 内容标签(services)/店铺商品/会员价/条码/操作员购物车；搜索索引删除扇出；提交后派发 item delete 事件；写操作员日志。
 * supplier 操作员走供应商删除（is_market=1 禁删，并递归删除平台池商品）。
 */
@Schema(name = "GoodsItemsDeleteSuccessEnvelope")
public class GoodsItemsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public GoodsItemsDeleteDataDoc data;

	@Schema(name = "GoodsItemsDeleteData")
	public static class GoodsItemsDeleteDataDoc {

		@Schema(description = "固定 true（删除成功）", example = "true")
		public Boolean status;
	}
}