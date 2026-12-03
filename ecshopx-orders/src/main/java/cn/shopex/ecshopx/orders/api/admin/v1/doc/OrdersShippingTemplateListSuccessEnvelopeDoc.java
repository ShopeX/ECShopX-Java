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
import java.util.List;

/**
 * 仅 OpenAPI 文档；运费模板列表成功信封（**标准 ApiResult**，ShippingTemplateController.getShippingTemplatesList:96）。
 * data 恒 2 键 total_count/list（ShippingTemplateAdminListService.getShippingTemplatesList:51-135）。
 * 过滤：status 真值（非空白非 \"0\"）→ 仅启用；is_free **宽松 ≠ -1 即精确匹配**（**空白串也匹配 is_free=''**，-1/数值 -1 忽略）；
 * valuation 真值 → 精确；supplier_id 恒 eq（supplier 会话=operator_id，否则 0）；
 * distributor 范围：distributor 会话 → eq JWT distributor_id；productModel=platform → eq JWT distributor_id、
 * standard → eq 0；否则不加 distributor 条件。create_time DESC；page 缺省 1/pageSize 缺省 50 上限 200（非法/越界归缺省）。
 * 行 = toTemplateDetailRow 恒 16 键（复用 OrdersShippingTemplateDetailRow）+ name 语言切片批量覆写。
 * 副作用：无（只读 + 语言切片读 + productModel 读）；GET 不触发 @ShopLog。@Activated(routeAlias="shipping.templates.list")。
 */
@Schema(name = "OrdersShippingTemplateListSuccessEnvelope")
public class OrdersShippingTemplateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersShippingTemplateListDataDoc data;

	@Schema(name = "OrdersShippingTemplateListData")
	public static class OrdersShippingTemplateListDataDoc {

		@Schema(description = "总条数", example = "3")
		public Long total_count;

		@Schema(description = "模板行数组（create_time 降序；每行 16 键，见 OrdersShippingTemplateDetailRow；无 → []）")
		public List<OrdersShippingTemplateDetailRowDoc> list;
	}
}