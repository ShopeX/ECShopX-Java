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
 * 仅 OpenAPI 文档；更新商品成功信封（标准 ApiResult，ItemsController.updateItems）。
 * data 固定 {status:true}。副作用（事务）：更新前清理（删除移除的 SKU/规格参数关系/条码/积分/库存/店铺商品/分类关系，
 * services 内容标签）+ upsert items（单/多规格）或 supplier_items + 多语言 + 药品数据 + 默认商品标记；
 * 提交后派发商品事件、店铺商品同步、搜索索引脏标记；供应商商品分支写审核（rejected 重置已同步副本）；写操作员日志。
 */
@Schema(name = "GoodsItemsUpdateSuccessEnvelope")
public class GoodsItemsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果")
	public GoodsItemsUpdateDataDoc data;

	@Schema(name = "GoodsItemsUpdateData")
	public static class GoodsItemsUpdateDataDoc {

		@Schema(description = "固定 true（更新成功）", example = "true")
		public Boolean status;
	}
}