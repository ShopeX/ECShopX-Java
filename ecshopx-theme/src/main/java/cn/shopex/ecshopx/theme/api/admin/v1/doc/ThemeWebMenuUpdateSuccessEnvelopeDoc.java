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
 * 仅 OpenAPI 文档；编辑 Web 菜单成功信封（标准 ApiResult）。副作用（@Transactional）：UPDATE web_menus（先校验存在+归属，
 * 否则 422「菜单不存在」；非 null 字段才更新 + updated_at=now）。
 * @Activated(routeAlias="webmenu.update")；PUT 触发类级 @ShopLog。
 */
@Schema(name = "ThemeWebMenuUpdateSuccessEnvelope")
public class ThemeWebMenuUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后菜单（恒 6 键）")
	public ThemeWebMenuUpdateDataDoc data;
}
