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
 * 仅 OpenAPI 文档；大转盘统计 data（TurntableLogCountService.getLogCount:40-45，恒 4 键 Long）。
 */
@Schema(name = "PromotionsTurntableCountData")
public class PromotionsTurntableCountDataDoc {

	@Schema(description = "抽奖总次数", example = "100")
	public Long total;

	@Schema(description = "参与人数（去重 user）", example = "50")
	public Long totalUser;

	@Schema(description = "中奖次数（非 thanks）", example = "30")
	public Long totalGet;

	@Schema(description = "中奖人数（非 thanks 去重 user）", example = "20")
	public Long totalGetUser;
}
