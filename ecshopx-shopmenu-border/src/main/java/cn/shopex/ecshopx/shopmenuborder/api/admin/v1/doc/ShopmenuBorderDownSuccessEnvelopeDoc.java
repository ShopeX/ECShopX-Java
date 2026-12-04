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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出平台菜单成功信封（**非 ApiResult：控制器直接返回 {"data":{name,file}}，无 code/msg 键**）。
 * 只读，无写副作用。@Activated(routeAlias="super.admin.shopmenu.down")；类级 @ShopLog。
 */
@Schema(name = "ShopmenuBorderDownSuccessEnvelope")
public class ShopmenuBorderDownSuccessEnvelopeDoc {

	@Schema(description = "导出结果（恒 2 键）")
	public ShopmenuBorderDownDataDoc data;
}
