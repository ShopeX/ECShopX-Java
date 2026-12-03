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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除运费模板失败信封（HTTP 仍 200）：
 * ResourceException 经 OrdersAdminV1ExceptionAdvice 写出 {data:{message,status_code:422}}（有商品关联/删除的数据不存在）；
 * **BadRequestException 方法级 badRequest=DINGO_400 → 嵌入 400**（本方法体无 BadRequest 路径，
 * 但 @Activated 之外的框架级 BadRequest 若出现按 400 渲染）。本 doc 建模 422 形态。
 */
@Schema(name = "OrdersShippingTemplateDeleteFailEnvelope", description = "删除失败（HTTP 200，data.status_code=422）")
public class OrdersShippingTemplateDeleteFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersShippingTemplateDeleteFailDataDoc data;

	@Schema(name = "OrdersShippingTemplateDeleteFailData")
	public static class OrdersShippingTemplateDeleteFailDataDoc {

		@Schema(description = "错误文案：有商品关联, 不能删除 / 删除的数据不存在", example = "有商品关联, 不能删除")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}