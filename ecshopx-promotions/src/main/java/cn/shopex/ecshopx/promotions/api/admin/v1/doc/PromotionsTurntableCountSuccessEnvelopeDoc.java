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
 * 仅 OpenAPI 文档；大转盘统计成功信封（标准 ApiResult，TurntableController.getLogCount）。
 * data 恒 4 键（Long，null→0）：total 抽奖总次数 / totalUser 参与人数（去重）/ totalGet 中奖次数（非 thanks）/
 * totalGetUser 中奖人数（非 thanks 去重）。COUNT 均带 company_id+act_id 条件。
 * 副作用：无（只读 COUNT ×4）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.turntable.log.count.get")。
 */
@Schema(name = "PromotionsTurntableCountSuccessEnvelope")
public class PromotionsTurntableCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计（恒 4 键）", example = "")
	public PromotionsTurntableCountDataDoc data;

}
