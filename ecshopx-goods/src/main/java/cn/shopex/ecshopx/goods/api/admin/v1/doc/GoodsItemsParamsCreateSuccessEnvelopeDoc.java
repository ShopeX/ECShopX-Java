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
 * 仅 OpenAPI 文档；商品参数（属性值）创建成功信封（标准 ApiResult，ItemsController.createItemsParams）。
 * data 固定 {status:boolean}：插入 items_attribute_values 后自增 ID ≥1 → true；ID null/<1 → false（多语言 upsert 不执行）。
 * 副作用（事务）：INSERT items_attribute_values（attribute_id/company_id/shop_id/attribute_value/sort/image_url/created/updated）
 * + 多语言 upsert（attribute_value 字段，按 country_code）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsItemsParamsCreateSuccessEnvelope")
public class GoodsItemsParamsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果")
	public GoodsItemsParamsCreateDataDoc data;

	@Schema(name = "GoodsItemsParamsCreateData")
	public static class GoodsItemsParamsCreateDataDoc {

		@Schema(description = "创建结果（插入自增 ID ≥1 → true；ID null/<1 → false）", example = "true")
		public Boolean status;
	}
}