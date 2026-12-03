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
 * 仅 OpenAPI 文档；添加运费模板成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * ShippingTemplateController.createShippingTemplates:137）。data=新建模板详情行（恒 16 键，见 OrdersShippingTemplateDetailRow；
 * protect/protect_rate/minprice 恒 null，name 语言切片覆写）。
 * 副作用（@Transactional）：INSERT shipping_templates（template_id 空 → 422「运费模板创建失败」回滚）+
 * name 语言切片 saveLang（common_lang_mod）；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="shipping.templates.create")。
 */
@Schema(name = "OrdersShippingTemplateCreateSuccessEnvelope")
public class OrdersShippingTemplateCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建模板详情（恒 16 键）")
	public OrdersShippingTemplateDetailRowDoc data;
}