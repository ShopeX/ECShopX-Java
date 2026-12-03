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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新商品成功信封（**标准 ApiResult**，ItemsController.updateItems:1043）。
 * data 恒 1 键 status（Boolean true；不返回 item_id）。
 * 副作用：UPDATE pointsmall_items（多规格逐 SKU upsert，**缺失 SKU 删除** + Redis 库存删除）
 * + 统一回写 default_item_id/goods_id/is_default + Redis 库存 + 规格/参数/品牌/分类关联重写 + 多语言 + 药品数据；
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="pointsmall.goods.items.update")。
 */
@Schema(name = "PointsmallItemsUpdateSuccessEnvelope")
public class PointsmallItemsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public PointsmallItemsUpdateDataDoc data;

	@Schema(name = "PointsmallItemsUpdateData")
	public static class PointsmallItemsUpdateDataDoc {

		@Schema(description = "固定布尔 true（更新完成）", example = "true")
		public Boolean status;
	}
}