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
 * 仅 OpenAPI 文档；注册引导营销配置成功信封（标准 ApiResult，RegisterPromotionsController.getRegisterPromotionsConfig）。
 * data 三形态：register_type=all → **{general,membercard} 对象**（各为 8 键 DB 行或 7 键占位行；无任何 DB 行 → **[]**）；
 * 单类型（缺省 general）→ 8 键行（id ASC LIMIT 1）；查无 → **[]**。
 * 副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.register.get")。
 */
@Schema(name = "PromotionsRegisterConfigSuccessEnvelope")
public class PromotionsRegisterConfigSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "三形态：all → {general,membercard}；单类型 → 8 键行；查无 → []")
	public PromotionsRegisterConfigDataDoc data;

	@Schema(name = "PromotionsRegisterConfigAllData", description = "all 分支：general/membercard 各为 DB 行（PromotionsRegisterConfigRow）或占位行（PromotionsRegisterConfigPlaceholderRow）")
	public static class PromotionsRegisterConfigDataDoc {

		@Schema(ref = "#/components/schemas/PromotionsRegisterConfigRow",
				description = "普通注册配置：DB 行 8 键（全量见 PromotionsRegisterConfigRow）/ 无 DB 行时占位 7 键（PromotionsRegisterConfigPlaceholderRow）")
		public Object general;

		@Schema(ref = "#/components/schemas/PromotionsRegisterConfigRow",
				description = "会员卡注册配置：DB 行 8 键（全量见 PromotionsRegisterConfigRow）/ 无 DB 行时占位 7 键（PromotionsRegisterConfigPlaceholderRow）")
		public Object membercard;
	}
}