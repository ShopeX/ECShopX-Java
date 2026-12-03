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
 * 仅 OpenAPI 文档；保存注册引导营销成功信封（标准 ApiResult，RegisterPromotionsController.saveRegisterPromotionsConfig）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（@Transactional）：id 有效 UPDATE / 否则 INSERT register_promotions + 多语言 ad_title/ad_pic UPSERT +
 * distributor 类型全删重建 distributor_promotions（promotion_type=register）；无异步任务。POST 触发 @ShopLog。
 * @Activated(routeAlias="Promotions.register.add"（首字母大写 P 原样）)。
 */
@Schema(name = "PromotionsRegisterConfigSaveSuccessEnvelope")
public class PromotionsRegisterConfigSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsRegisterConfigSaveDataDoc data;

	@Schema(name = "PromotionsRegisterConfigSaveData")
	public static class PromotionsRegisterConfigSaveDataDoc {

		@Schema(description = "保存成功，恒 true", example = "true")
		public Boolean status;
	}
}