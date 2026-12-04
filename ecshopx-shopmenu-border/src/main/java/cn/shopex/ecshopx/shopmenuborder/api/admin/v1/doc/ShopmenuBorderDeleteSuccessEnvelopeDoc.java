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
 * 仅 OpenAPI 文档；删除平台菜单成功信封（标准 ApiResult）。
 * 副作用（TransactionTemplate）：先查子菜单（**pid=ID AND disabled=false，不带公司过滤**）——有则 422「当前菜单还有子菜单，不可删除」；
 * 否则 DELETE shop_menu_rel_type + shop_menu（**均按 shopmenu_id 直删，不带公司过滤（实现如此）**）。
 * 成功后写操作员日志（失败静默）。DELETE 触发 @ShopLog。@Activated(routeAlias="super.admin.shopmenu.del")。
 */
@Schema(name = "ShopmenuBorderDeleteSuccessEnvelope")
public class ShopmenuBorderDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ShopmenuBorderDeleteSuccessDataDoc data;
}
