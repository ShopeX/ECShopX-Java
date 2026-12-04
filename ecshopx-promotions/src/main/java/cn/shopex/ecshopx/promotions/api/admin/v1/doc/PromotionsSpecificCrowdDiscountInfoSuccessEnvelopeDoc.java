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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；定向促销详情成功信封（标准 ApiResult，SpecificCrowdDiscountController.getSpecificCrowdDiscountInfo）。
 * data 双形态：命中 → 15 键行；**id 缺失/空白/非数字/查无 → 空数组 []（不报错）**。
 * 只读（单行 SELECT + member_tags SELECT）；GET 不触发 @ShopLog。@Activated(routeAlias="specific.crowd.discount.info")。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountInfoSuccessEnvelope")
public class PromotionsSpecificCrowdDiscountInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "命中 → 15 键详情行；缺失/非数字/查无 → 空数组 []",
			oneOf = {PromotionsSpecificCrowdDiscountInfoRowDoc.class, java.util.List.class})
	public Object data;
}
