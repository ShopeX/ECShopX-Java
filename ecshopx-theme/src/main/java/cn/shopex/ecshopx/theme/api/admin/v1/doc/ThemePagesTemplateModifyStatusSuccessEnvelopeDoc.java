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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板状态变更成功信封（标准 ApiResult）。
 * 副作用（@Transactional）：status=1 时同组启用模板批量置 2；UPDATE 目标行 timer_time（恒写，解析值或 0）/
 * status/timer_status（非 0 才写）/启用时间（status=1）；0 行 → 422「未查询到更新数据」。PUT 触发 @ShopLog。
 * @Activated(routeAlias="pagestemplate.modifyStatus")。
 */
@Schema(name = "ThemePagesTemplateModifyStatusSuccessEnvelope")
public class ThemePagesTemplateModifyStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ThemePagesTemplateModifyStatusSuccessDataDoc data;
}
