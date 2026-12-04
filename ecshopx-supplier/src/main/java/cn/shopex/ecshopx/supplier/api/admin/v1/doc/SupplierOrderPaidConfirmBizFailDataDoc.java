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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；确认付款业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "SupplierOrderPaidConfirmBizFailData")
public class SupplierOrderPaidConfirmBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效 / operator_id 无效（JWT）/ 订单不存在（order_id null/0/查无/非本供应商）/订单不是待确认状态（非 WAIT_PAID_CONFIRM 或并发已确认）/ 未查询到更新数据（主订单 UPDATE 0 行）/未查询到店铺信息 / 创建交易单失败，请检查参数 / 创建交易失败 / 优惠信息格式错误 / 订单金额无效 / 生成交易单号失败 / 更新订单不存在 / 更新已处理，不需要更新（交易写入链路）",
			example = "订单不是待确认状态")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
