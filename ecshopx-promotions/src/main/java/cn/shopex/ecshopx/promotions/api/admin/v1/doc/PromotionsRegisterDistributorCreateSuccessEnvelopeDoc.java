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
 * 仅 OpenAPI 文档；注册促销分销商成功信封（标准 ApiResult，RegisterController.createRegister）。
 * data 恒 1 键 status=true（复用 PromotionsRegisterConfigSaveData）。
 * 副作用（@Transactional）：UPSERT register_promotions + 多语言 ad 字段 + distributor 关联全删重建；无异步。POST 触发 @ShopLog。
 * @Activated(routeAlias="Promotions.register.add"（与保存注册引导营销同别名）)。
 */
@Schema(name = "PromotionsRegisterDistributorCreateSuccessEnvelope")
public class PromotionsRegisterDistributorCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=true）")
	public PromotionsRegisterConfigSaveSuccessEnvelopeDoc.PromotionsRegisterConfigSaveDataDoc data;
}