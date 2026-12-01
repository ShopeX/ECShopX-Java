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
 * 仅 OpenAPI 文档；删除属性成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ItemsAttributesController.deleteItemsAttributes）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ItemsAttributesDeleteService.deleteAttr}（@Transactional）：先校验关联（普通商品/积分商城商品），
 * 再 DELETE items_attributes 与 items_attribute_values（company_id + attribute_id）；**无行数检查，幂等**
 * （attribute_id 非数字 → 按 0 处理，无匹配行也返回 status:true）。
 * 本 Controller 无类级 @DingoResponse：失败均为真实 HTTP 状态 + 标准 ApiResult（见 GoodsAttributesDeletePlainFailEnvelope）。
 * @Activated(routeAlias="goods.attributes.delete")。
 */
@Schema(name = "GoodsAttributesDeleteSuccessEnvelope")
public class GoodsAttributesDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public GoodsAttributesDeleteDataDoc data;

	@Schema(name = "GoodsAttributesDeleteData")
	public static class GoodsAttributesDeleteDataDoc {

		@Schema(description = "操作是否成功（固定 true；无匹配行也幂等 true）", example = "true")
		public Boolean status;
	}
}