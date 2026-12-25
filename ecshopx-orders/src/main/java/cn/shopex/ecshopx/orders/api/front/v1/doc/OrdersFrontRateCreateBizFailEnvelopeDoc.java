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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 用户评价业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappTradeRateAddRateService / WxappTradeRateAddRateTxService）：
 * 订单不存在（company_id+order_id 查无；或末尾订单 UPDATE 非 1 行）；商品不存在（item 行查无，pointsmall 查积分商城表）；
 * 订单商品不存在（is_rate 回写非 1 行）；评价包含禁用词，无法提交（全局审核关且拒绝提交启用时任一条命中禁用词，整单不入库）；
 * {异常原文}/操作失败（事务内未处理异常兜底，msg 空时固定 操作失败）。
 * **嵌入 400**：order_id/rates/item_id/content/star/pics 参数校验系列（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontRateCreateBizFailEnvelope",
		description = "用户评价业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontRateCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRateCreateBizFailDataDoc data;

	@Schema(name = "OrdersFrontRateCreateBizFailData")
	public static class OrdersFrontRateCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "商品不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}