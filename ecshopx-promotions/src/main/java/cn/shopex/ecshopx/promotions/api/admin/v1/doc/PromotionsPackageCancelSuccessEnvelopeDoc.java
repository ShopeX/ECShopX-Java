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
 * 仅 OpenAPI 文档；取消组合商品成功信封（标准 ApiResult，PackagePromotionCancelService.cancel）。
 * data 恒 18 键（id 字符串化、valid_grade 数组），见 PromotionsPackageCancelRow。
 * **不校验活动状态（可重复取消）**；但 **package_item 关联行缺失 → 失败**（catch-all）。
 * 副作用（@Transactional）：UPDATE 主表 end_time=now-1/updated=now + 逐 package_item 行同值 UPDATE（0 行即失败回滚）；
 * AFTER_COMMIT ASYNC Redis default 队列 job:138 SalespersonItemsShelvesJob（activityType=package）。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="promotions.package.cancel")。
 */
@Schema(name = "PromotionsPackageCancelSuccessEnvelope")
public class PromotionsPackageCancelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消后组合行（恒 18 键；end_time=now-1）")
	public PromotionsPackageCancelRowDoc data;
}