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
 * 仅 OpenAPI 文档；更新侧边栏成功信封（标准 ApiResult）。副作用（@Transactional）：UPDATE pages_side_bar（selectOne company_id+id，
 * 不存在 → 422「未查询到更新数据」；白名单列提供才更新 + updated=now）后 selectById 回读。
 * @Activated(routeAlias="pages.sidebar.update")；PUT 触发类级 @ShopLog。
 */
@Schema(name = "ThemeSideBarUpdateSuccessEnvelope")
public class ThemeSideBarUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后行（恒 7 键，pages 原样逗号串）")
	public ThemeSideBarUpdateRowDoc data;
}
