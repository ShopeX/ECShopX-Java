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
 * 仅 OpenAPI 文档；复制大转盘活动成功信封（标准 ApiResult，TurntableConfigService.copyTurntableActivity）。
 * data 恒 3 键：result=true、id=新活动 ID（insert 回填缺失 → 0）、config_version 恒 1。
 * 副本规则：activity_name=源名+" 副本"（源 null → 空串，**不加后缀**）、area_id=0、cost_type=2（积分）、activity_type=wheel、
 * begin_time 沿用源、**end_time 源已过期（≤now）→ now+86400**、cost_value/limit_total/limit_day/activity_template_config/intro 沿用源、
 * prize_data 逐项 **prize_id 重生成（UUID 去横线 32 位）**（源 JSON 非法 → 422「奖项数据格式错误」）。
 * 副作用（@Transactional）：INSERT lucky_draw_activity + 多语言 applyAfterInsert（activity_name/intro）；无异步任务。POST 触发 @ShopLog。
 * @Activated(routeAlias="promotions.turntable.copy")。
 */
@Schema(name = "PromotionsTurntableCopySuccessEnvelope")
public class PromotionsTurntableCopySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 3 键）")
	public PromotionsTurntableCopyDataDoc data;

	@Schema(name = "PromotionsTurntableCopyData")
	public static class PromotionsTurntableCopyDataDoc {

		@Schema(description = "复制成功，恒 true", example = "true")
		public Boolean result;

		@Schema(description = "新活动 ID（insert 回填；缺失 → 0）", example = "2")
		public Long id;

		@Schema(description = "新活动配置版本，恒 1", example = "1")
		public Long config_version;
	}
}
