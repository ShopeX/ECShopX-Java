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
 * 仅 OpenAPI 文档；商品关联标签成功信封（标准 ApiResult，ItemsTagsController.tagsRelItem）。
 * data 固定 {status:true}。
 * 副作用（事务）：items_rel_tags 差量同步/先删后插（按写入分支）；提交后派发 ItemTagEditEvent（{company_id}，异步）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsTagsRelItemSuccessEnvelope")
public class GoodsTagsRelItemSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "关联结果")
	public GoodsTagsRelItemDataDoc data;

	@Schema(name = "GoodsTagsRelItemData")
	public static class GoodsTagsRelItemDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}