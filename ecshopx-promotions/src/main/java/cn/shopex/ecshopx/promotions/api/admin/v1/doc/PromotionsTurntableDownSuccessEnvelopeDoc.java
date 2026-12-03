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
 * 仅 OpenAPI 文档；大转盘活动下架成功信封（标准 ApiResult，TurntableController.downLuckyDrawActivity）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（TurntableConfigService.downLuckyDrawActivity @Transactional）：UPDATE end_time=now、updated=now
 * WHERE id+company_id（0 行 → 422「未查询到更新数据」）；@ShopLog **GET 不触发**。
 * @Activated(routeAlias="promotions.turntable.down")。
 */
@Schema(name = "PromotionsTurntableDownSuccessEnvelope")
public class PromotionsTurntableDownSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）", example = "")
	public PromotionsTurntableDownDataDoc data;

}
