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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；一键核销业务失败 data（ResourceException → 嵌入 422）。
 * 文案：活动ID必填（activity_id 宽松解析 ≤0）/ 活动不存在（无行/他租户/**chief 不匹配同文案**）/ 未确认收货不能核销（delivery_status≠SUCCESS）/ 此订单不存在！/ 核销操作无效 / 订单类型不允许核销（order_class≠community）/ 订单未支付，无法核销 / 订单取消状态不允许核销 / 订单状态已变更，无法核销（CAS PENDING 0 行）。
 */
@Schema(name = "CommunityBatchWriteoffBizFailData")
public class CommunityBatchWriteoffBizFailDataDoc {

	@Schema(description = "错误文案（九种固定）", example = "未确认收货不能核销")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
