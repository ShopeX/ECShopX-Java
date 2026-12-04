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
 * 仅 OpenAPI 文档；获取售后商品价格 data（恒 1 键 price，单位分）。
 * 算法：total_fee=0 时回退 item_fee；number=购买数 → 全额；整除 → 单价×number；否则 floor 单价×number，但 number=剩余可申请数 → total_fee−已退合计（尾差兜底）。只读无副作用。
 */
@Schema(name = "AftersalesFrontPriceData")
public class AftersalesFrontPriceDataDoc {

	@Schema(description = "可退金额（分）", example = "100")
	public Long price;
}
