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
 * 仅 OpenAPI 文档；扫码核销业务失败 data（message + status_code 422）。
 * 文案：code参数必填（controller 空白）/ 核销码已过期（Redis 无映射/非法数字）/ 订单不存在 / 只能核销自己开团的订单（关联无行或 chief 不匹配）/ 核销自提订单有误（code 前 6 位前导数字 ≠ ziti_code）/ 该订单已完成自提，请重新确认 / 订单有未处理的取消申请，不能核销 / 此订单不存在！/ 核销操作无效 / 订单类型不允许核销 / 订单未支付，无法核销 / 订单取消状态不允许核销 / 订单状态已变更，无法核销。
 */
@Schema(name = "CommunityQrWriteoffBizFailData")
public class CommunityQrWriteoffBizFailDataDoc {

	@Schema(description = "错误文案（十三种固定）", example = "核销码已过期")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
