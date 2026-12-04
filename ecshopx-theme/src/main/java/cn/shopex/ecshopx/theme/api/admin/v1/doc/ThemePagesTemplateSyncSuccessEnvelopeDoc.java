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
 * 仅 OpenAPI 文档；模板同步成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用：**ASYNC Redis slow 队列 job:37:ThemeBundle\\Jobs\\PagesTemplateSyncJob**（平台默认重试；
 * payload：company_id/pages_template_id/is_all_distributor/distributor_ids（非 null 时）/locale_tag）。结果由任务侧落库。
 * PUT 触发 @ShopLog。@Activated(routeAlias="pagestemplate.sync")。
 */
@Schema(name = "ThemePagesTemplateSyncSuccessEnvelope")
public class ThemePagesTemplateSyncSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public ThemePagesTemplateSyncSuccessDataDoc data;
}
