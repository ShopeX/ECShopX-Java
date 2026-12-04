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
 * 仅 OpenAPI 文档；创建定向促销成功信封（标准 ApiResult，SpecificCrowdDiscountCreateService.createSpecificCrowdDiscount）。
 * data=写入行 toColumnMap 恒 12 键。副作用（类级 @Transactional）：INSERT specific_crowd_discount（或 id 命中转 UPDATE）；
 * member_tag 存在性 SELECT；无多语言/异步/第三方。POST 触发 @ShopLog。@Activated(routeAlias="specific.crowd.discount.add")。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountCreateSuccessEnvelope")
public class PromotionsSpecificCrowdDiscountCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "写入行（恒 12 键）")
	public PromotionsSpecificCrowdDiscountCreateRowDoc data;
}
