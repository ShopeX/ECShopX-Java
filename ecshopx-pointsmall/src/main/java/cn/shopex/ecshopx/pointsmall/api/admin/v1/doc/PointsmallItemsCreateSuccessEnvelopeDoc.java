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
 * 仅 OpenAPI 文档；添加商品成功信封（**标准 ApiResult**，ItemsController.createItems:166）。
 * data 恒 1 键 status（Boolean true；**不返回 item_id**）。
 * 副作用：INSERT pointsmall_items（多规格多行）+ 统一回写 default_item_id/goods_id/is_default + Redis 库存
 * + 规格/参数/品牌/分类关联（isCreateRelData 非 false）+ 多语言写入 + 药品数据；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="pointsmall.goods.items.create")。
 */
@Schema(name = "PointsmallItemsCreateSuccessEnvelope")
public class PointsmallItemsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果（恒 1 键）")
	public PointsmallItemsCreateDataDoc data;

	@Schema(name = "PointsmallItemsCreateData")
	public static class PointsmallItemsCreateDataDoc {

		@Schema(description = "固定布尔 true（创建完成）", example = "true")
		public Boolean status;
	}
}