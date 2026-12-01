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
 * 仅 OpenAPI 文档；更新属性成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ItemsAttributesController.updateItemsAttributes）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ItemsAttributesUpdateService.updateAttr}：UPDATE items_attributes 主表（白名单差量 + updated 刷新）
 * + 多语言同步；非 brand 类型属性值差量同步（TransactionTemplate 内 DELETE/UPDATE/INSERT items_attribute_values + 多语言）。
 * 本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult（见 GoodsAttributesUpdatePlainFailEnvelope）。
 * @Activated(routeAlias="goods.attributes.update")。
 */
@Schema(name = "GoodsAttributesUpdateSuccessEnvelope")
public class GoodsAttributesUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public GoodsAttributesUpdateDataDoc data;

	@Schema(name = "GoodsAttributesUpdateData")
	public static class GoodsAttributesUpdateDataDoc {

		@Schema(description = "操作是否成功（更新完成固定 true）", example = "true")
		public Boolean status;
	}
}