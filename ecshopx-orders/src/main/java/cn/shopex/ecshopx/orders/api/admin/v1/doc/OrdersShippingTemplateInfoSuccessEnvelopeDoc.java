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
 * 仅 OpenAPI 文档；运费模板详情成功信封（**标准 ApiResult&lt;Object&gt;**，ShippingTemplateController.getShippingTemplatesInfo:107）。
 * data 双形态（ShippingTemplateAdminInfoService.getShippingTemplatesInfo:44-58）：
 * ① id 非数字/≤0 或公司内查无 → **[]（空数组，仍 code=200，不报错）**；
 * ② 命中 → 详情行恒 16 键（复用 OrdersShippingTemplateDetailRow，name 语言切片覆写；
 * **仅 company_id 匹配，不含 distributor/supplier 范围**）。本 schema 建模命中形态；[] 形态见 examples。
 * 副作用：无（只读 + 语言切片读）；GET 不触发 @ShopLog。@Activated(routeAlias="shipping.templates.info")。
 */
@Schema(name = "OrdersShippingTemplateInfoSuccessEnvelope")
public class OrdersShippingTemplateInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "模板详情（恒 16 键；id 无效/查无 → **[]**，见 examples）")
	public OrdersShippingTemplateDetailRowDoc data;
}