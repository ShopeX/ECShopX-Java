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
 * 仅 OpenAPI 文档；更新运费模板成功信封（**标准 ApiResult**，ShippingTemplateController.updateShippingTemplates:169）。
 * data=更新后重查详情行（恒 16 键，复用 OrdersShippingTemplateDetailRow；name 语言切片覆写）。
 * 副作用（@Transactional）：UPDATE shipping_templates（status 恒覆写、默认语言 name 覆写、is_free/valuation/fee/free_conf 按键、
 * nopost_conf 恒覆写、update_time）+ name 语言切片 updateLangData；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="shipping.templates.update")。
 */
@Schema(name = "OrdersShippingTemplateUpdateSuccessEnvelope")
public class OrdersShippingTemplateUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后模板详情（恒 16 键）")
	public OrdersShippingTemplateDetailRowDoc data;
}