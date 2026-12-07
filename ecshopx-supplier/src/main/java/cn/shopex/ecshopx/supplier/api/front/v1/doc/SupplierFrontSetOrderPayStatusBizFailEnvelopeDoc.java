/**
 * Copyright 2019-2026 ShopeeX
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

package cn.shopex.ecshopx.supplier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；已转账**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（按校验顺序）：
 * <ul>
 *   <li>**订单号不能为空** —— 合并后 order_id 为 null/空白</li>
 *   <li>**请稍后再试** —— Redis 键 supplier:setOrderPayStatus:{order_id} 仍存在（3 秒防抖）</li>
 *   <li>**订单不存在或无权操作** —— order_id 非纯数字，或按 (company_id, order_id, user_id) 查主订单为空</li>
 *   <li>**非线下支付订单** —— pay_type 不属 offline/offline_pay</li>
 *   <li>**订单非待支付状态** —— order_status ≠ NOTPAY</li>
 *   <li>**未查询到更新数据**（硬编码中文）—— 主订单 UPDATE 影响行数 ≠1</li>
 *   <li>**未找到可更新的数据** —— 存在 NOTPAY 子订单但 UPDATE 影响 0 行</li>
 *   <li>**操作失败：{原始异常 message}** —— 事务内非 ResourceException 的运行时异常</li>
 * </ul>
 */
@Schema(
		name = "SupplierFrontSetOrderPayStatusBizFailEnvelope",
		description = "已转账业务失败信封（HTTP 200，data.status_code=422）")
public class SupplierFrontSetOrderPayStatusBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SupplierFrontSetOrderPayStatusBizFailDataDoc data;

	@Schema(name = "SupplierFrontSetOrderPayStatusBizFailData")
	public static class SupplierFrontSetOrderPayStatusBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "订单非待支付状态")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
