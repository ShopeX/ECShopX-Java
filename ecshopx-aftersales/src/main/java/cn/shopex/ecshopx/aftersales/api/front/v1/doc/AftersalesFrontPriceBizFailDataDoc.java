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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；价格查询业务失败 data（message + status_code 422；HTTP 仍 200）。
 * 文案：订单号必传 / 商品ID必传 / 商品数量必传 / 企业ID必填 / 用户ID必填（矩阵全角逗号拼接；number 非整数亦「商品数量必传」）/ 订单号为{id}的订单不存在 / 商品不存在（item_id 字符串 trim 匹配订单行）/ 超过购买数量 / 超过申请数量 / 售后单号无效（aftersales_bn 提供但非 long）。
 */
@Schema(name = "AftersalesFrontPriceBizFailData")
public class AftersalesFrontPriceBizFailDataDoc {

	@Schema(description = "错误文案（十种固定/拼接/动态 id）", example = "超过申请数量")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
