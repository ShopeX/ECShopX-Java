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
 * 仅 OpenAPI 文档；运费模板成功信封（标准 ApiResult，ItemsController.setItemsTemplate）。
 * data 固定 {status:true}。
 * 副作用（事务）：平台按 default_item_id 更新 items.templates_id（同 SPU 全部 SKU）；
 * supplier 分支更新 supplier_items.templates_id + audit_status=processing，关联平台商品同步 templates_id；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsItemsTemplateSetSuccessEnvelope")
public class GoodsItemsTemplateSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public GoodsItemsTemplateSetDataDoc data;

	@Schema(name = "GoodsItemsTemplateSetData")
	public static class GoodsItemsTemplateSetDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}