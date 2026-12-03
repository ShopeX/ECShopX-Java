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
 * 仅 OpenAPI 文档；百旺发票配置设置成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * InvoiceController.setBaiwangInvoiceSetting:263）。data 恒 3 键 {success:true,message:"百旺发票配置保存成功",data:15 键配置}
 * （BaiwangInvoiceSettingService.setBaiwangInvoiceSetting:134-138；saveData:83-108，
 * 配置对象复用查询端组件 OrdersBaiwangInvoiceSettingConfig）。
 * 副作用：写 Redis 键 BaiwangInvoiceSetting:{company_id}（JSON 序列化失败 → 422「保存失败」；
 * Redis 连接异常 → 422「保存失败，Redis 连接异常」）+ 清除百旺 access/refresh token 缓存（clearBaiwangCache:336-345，异常吞掉）；
 * 无 DB/异步/第三方；@ShopLog 非 GET 操作员日志。本方法无 @Activated。
 * 服务 success=false 时控制器转 ResourceException(message) → HTTP 200 嵌入 422（message 空回落「请求失败」）。
 */
@Schema(name = "OrdersBaiwangInvoiceSettingSetSuccessEnvelope")
public class OrdersBaiwangInvoiceSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果信封（恒 3 键）")
	public OrdersBaiwangInvoiceSettingSetDataDoc data;

	@Schema(name = "OrdersBaiwangInvoiceSettingSetData")
	public static class OrdersBaiwangInvoiceSettingSetDataDoc {

		@Schema(description = "固定布尔 true（失败形态经控制器转嵌入 422，不会以 success=false 返回）", example = "true")
		public Boolean success;

		@Schema(description = "固定「百旺发票配置保存成功」", example = "百旺发票配置保存成功")
		public String message;

		@Schema(description = "保存后的配置（15 键，见 OrdersBaiwangInvoiceSettingConfig；含 updated_at 本次写入 Unix 秒）")
		public OrdersBaiwangInvoiceSettingGetSuccessEnvelopeDoc.OrdersBaiwangInvoiceSettingConfigDoc data;
	}
}