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
 * 仅 OpenAPI 文档；活动有效数量检查成功信封（标准 ApiResult，ActivityPromotionsController.checkActiveValidNum）。
 * **data 直接为 Boolean true（非对象）**，语义为该类型当前有效活动数 <1（可再创建）。
 * 副作用：无（只读 COUNT）；@ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="promotions.activity.validNum")。
 */
@Schema(name = "PromotionsAutomationValidNumSuccessEnvelope")
public class PromotionsAutomationValidNumSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "可再创建，恒 true（数量超限走 422）", example = "true")
	public Boolean data;

}
