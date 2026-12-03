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

package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；支付配置列表成功信封（**标准 ApiResult**，PaymentController.getPaymentSettingList:125）。
 * **data 直接为行数组（非 {list,total_count} 信封）**，0-2 元素：
 * adapay 行（is_open 真值 + 开户 step=4 + distributor 条件）与 wxpay 行（adapay 未加入且 wxpay is_open 严格 true）互斥；
 * hfpay 行独立追加（is_open 字符串严格 "true"）。见 PaymentSettingListItem。
 * distributor_id：前导数字宽松解析（LeadingNumberParser），null/空白/无前导数字 → 0。
 * 失败：JWT 属性/company_id 缺失/非数字 → 401 包装信封；hfPaymentSetting 存在但解析失败/证书同步失败 →
 * Resource「汇付天下参数未配置」→ HTTP 200 嵌入 422（GlobalExceptionHandler DINGO）。
 * 副作用：证书文件同步写本地磁盘（hfpay ensureCertificateFilesSynced）+ 只读 Redis/DB；GET 不触发 @ShopLog。
 * @Activated(routeAlias="trade.payment.setting.list")。
 */
@Schema(name = "PaymentSettingListSuccessEnvelope")
public class PaymentSettingListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付配置行数组（**data 直接为数组**；0-2 元素；adapay/wxpay 互斥 + hfpay 独立）")
	public List<PaymentSettingListItemDoc> data;
}