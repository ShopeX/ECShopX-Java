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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配置店铺价格或库存成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorController:2926）。data 恒 1 键 status=true。
 * 副作用（@Transactional）：按 filter 更新 distributor_items 列（is_can_sale/is_total_store/store/price）+ 商品可售同步；
 * 改价触发搜索索引 upsert；非仅库存时派发数云商品同步；写操作日志（log_type=operator）。@Activated(routeAlias="distributor.item.update")。
 */
@Schema(name = "DistributionItemsUpdateSuccessEnvelope")
public class DistributionItemsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置结果（恒 1 键）")
	public DistributionItemsUpdateDataDoc data;

	@Schema(name = "DistributionItemsUpdateData")
	public static class DistributionItemsUpdateDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}