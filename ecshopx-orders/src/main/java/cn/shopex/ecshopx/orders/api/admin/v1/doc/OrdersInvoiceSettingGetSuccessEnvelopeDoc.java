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

import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAllSettingsGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysInvoiceSettingGetSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开票配置查询成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * InvoiceController.getInvoiceSetting:865-870）。data 两形态
 * （InvoiceSettingRedisService.getInvoiceSetting:85-111，Redis 键 InvoiceSetting:{company_id}）：
 * <ul>
 * <li>非空 JSON 对象 → Map 原样透传（写侧 11 键白名单 OrderInvoiceSettingService.RULE_KEY_ORDER:37-49，
 * 复用查询端组件 CompanysInvoiceSettingGetData）；</li>
 * <li>无值/空白/非对象/空对象/读取或解析异常 → **[] 空数组**（复用 CompanysAllSettingsInvoiceEmptyArray）。</li>
 * </ul>
 * 副作用：无（只读 Redis；GET 不触发 @ShopLog；无异步/第三方/DB）。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceSettingGetSuccessEnvelope")
public class OrdersInvoiceSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "开票配置两形态：非空 JSON 对象 → 11 键上限透传（见 CompanysInvoiceSettingGetData）；"
					+ "未设置/非对象/空对象/读取或解析异常 → [] 空数组（见 CompanysAllSettingsInvoiceEmptyArray）",
			oneOf = {
				CompanysInvoiceSettingGetSuccessEnvelopeDoc.CompanysInvoiceSettingGetDataDoc.class,
				CompanysAllSettingsGetSuccessEnvelopeDoc.CompanysAllSettingsInvoiceEmptyArrayDoc.class
			})
	public Object data;
}