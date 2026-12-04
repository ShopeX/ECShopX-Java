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
 * 仅 OpenAPI 文档；定向促销列表成功信封（标准 ApiResult，SpecificCrowdDiscountCreateService.getSpecificCrowdDiscountList）。
 * data 恒 2 键：total_count（COUNT 总数）+ list（行数组，空页 []）。排序 created DESC, id ASC。
 * 只读（分页 SELECT + member_tags 批量 IN）；GET 不触发 @ShopLog。@Activated(routeAlias="specific.crowd.discount.list")。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountListSuccessEnvelope")
public class PromotionsSpecificCrowdDiscountListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public PromotionsSpecificCrowdDiscountListDataDoc data;

	@Schema(name = "PromotionsSpecificCrowdDiscountListData")
	public static class PromotionsSpecificCrowdDiscountListDataDoc {

		@Schema(description = "总条数（分页 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "行数组（15 键；空页 []）")
		public java.util.List<PromotionsSpecificCrowdDiscountListRowDoc> list;
	}
}
