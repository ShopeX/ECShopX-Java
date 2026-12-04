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
 * 仅 OpenAPI 文档；大转盘配置保存成功信封（标准 ApiResult，TurntableConfigService.setTurntableConfig）。
 * data 恒 3 键：result=true、id（新建回填缺失 → 0 / 编辑原 ID）、config_version（新建 1 / 编辑 db+1）。
 * 副作用（@Transactional）：新建 INSERT lucky_draw_activity（cost_type=2/area_id=0/wheel）+ 多语言 INSERT（activity_name/intro）；
 * 编辑 UPDATE（WHERE id+company+config_version，乐观锁）+ 多语言 DELETE+INSERT；无异步任务。POST 触发 @ShopLog。
 * @Activated(routeAlias="promotions.turntable.config.set")。
 */
@Schema(name = "PromotionsTurntableConfigSetSuccessEnvelope")
public class PromotionsTurntableConfigSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 3 键）")
	public PromotionsTurntableConfigSetDataDoc data;

	@Schema(name = "PromotionsTurntableConfigSetData")
	public static class PromotionsTurntableConfigSetDataDoc {

		@Schema(description = "保存成功，恒 true", example = "true")
		public Boolean result;

		@Schema(description = "活动 ID（新建回填，缺失 → 0；编辑原 ID）", example = "1")
		public Long id;

		@Schema(description = "配置版本（新建 1；编辑 db+1）", example = "2")
		public Long config_version;
	}
}
