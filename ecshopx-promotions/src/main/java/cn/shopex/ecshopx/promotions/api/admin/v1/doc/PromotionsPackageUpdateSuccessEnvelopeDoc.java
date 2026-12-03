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
 * 仅 OpenAPI 文档；更新组合商品成功信封（标准 ApiResult，PackagePromotionCreateService.update）。
 * data=重查行恒 18 键（toSnakeCaseRow，见 PromotionsPackageUpdateRow；AGREE/free_postage=true/reason=""）。
 * 副作用（@Transactional）：UPDATE 主表（**WHERE 仅 package_id，无 company 条件**；0 行 → 422「未查询到更新数据」）+
 * DELETE/重建 package_main_item 与 package_item 关联 + 总价重算 UPDATE；跨活动 guard（排除自身）失败 422 回滚；
 * **AFTER_COMMIT（无事务则立即）ASYNC Redis default 队列 job:138 SalespersonItemsShelvesJob（activityType=package）**。PUT 触发 @ShopLog。
 * @Activated(routeAlias="promotions.package.update")。
 */
@Schema(name = "PromotionsPackageUpdateSuccessEnvelope")
public class PromotionsPackageUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后组合行（恒 18 键；valid_grade 逗号串）")
	public PromotionsPackageUpdateRowDoc data;
}