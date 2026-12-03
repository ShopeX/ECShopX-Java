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
 * 仅 OpenAPI 文档；设置商品库存成功信封（**标准 ApiResult**，ItemsController.batchUpdateItemStore:1271）。
 * data 恒 1 键 status（Boolean true；单商品查无静默也成功）。
 * 副作用：SPU 分支 UPDATE 全部 SKU store/updated + 逐 SKU Redis 库存；单商品分支 selectById 更新 + Redis 库存；
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="pointsmall.goods.store.upate")〔路由别名原文拼写 upate〕。
 */
@Schema(name = "PointsmallItemsStoreUpdateSuccessEnvelope")
public class PointsmallItemsStoreUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public PointsmallItemsStoreUpdateDataDoc data;

	@Schema(name = "PointsmallItemsStoreUpdateData")
	public static class PointsmallItemsStoreUpdateDataDoc {

		@Schema(description = "固定布尔 true（批量库存更新完成）", example = "true")
		public Boolean status;
	}
}