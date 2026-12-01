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
 * 仅 OpenAPI 文档；添加商品成功信封（标准 ApiResult，ItemsController.createItems）。
 * data 固定 {status:true}。副作用（事务）：INSERT items（单/多规格）+ 条码/库存/规格关系 + 销售分类/品牌/参数关联
 * + 多语言 + 药品数据 + 默认商品标记；提交后派发 item add/create 事件、店铺商品同步、搜索索引脏标记；写操作员日志。
 * supplier_id>0 走供应商路径（supplier_items）。
 */
@Schema(name = "GoodsItemsCreateSuccessEnvelope")
public class GoodsItemsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果")
	public GoodsItemsCreateDataDoc data;

	@Schema(name = "GoodsItemsCreateData")
	public static class GoodsItemsCreateDataDoc {

		@Schema(description = "固定 true（创建成功）", example = "true")
		public Boolean status;
	}
}