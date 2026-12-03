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
 * 仅 OpenAPI 文档；后台发券成功信封（标准 ApiResult，GivePromotionsController.give）。
 * **data 直接为 Boolean true（非对象）**，语义为发券任务已入队：
 * ASYNC Redis slow 队列（SCHEDULE_GIVE_PROMOTIONS_ACTIVITY，payload company_id/distributor_id/sender/users/coupons/source_from=商城后台发放/trigger_time），
 * HTTP 不等待发券结果；结果见发券日志/失败记录接口。
 * sender：operator_type=staff → 员工-用户名-手机号；其他 → 用户名（JWT）。
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="promotions.give.create")。
 */
@Schema(name = "PromotionsGiveSuccessEnvelope")
public class PromotionsGiveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "任务已入队，恒 true（不代表发券完成）", example = "true")
	public Boolean data;

}
