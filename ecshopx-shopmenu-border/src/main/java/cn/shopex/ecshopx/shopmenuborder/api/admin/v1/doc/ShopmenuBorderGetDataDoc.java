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
 * 仅 OpenAPI 文档；平台菜单查询 data（恒 2 键 tree/list）。数据源：shop_menu WHERE company_id=0 AND disabled=false AND version=?
 * ORDER BY pid,sort **LIMIT 1000**；无行/版本非法 → {tree:[],list:[]}。
 */
@Schema(name = "ShopmenuBorderGetData")
public class ShopmenuBorderGetDataDoc {

	@Schema(description = "菜单树（顶级 pid=0 起，仅 is_show 真值行；深度优先）")
	public java.util.List<ShopmenuBorderGetTreeNodeDoc> tree;

	@Schema(description = "平铺列表（含 is_show=false 行；每行恒 20 键+条件键 name_lang）")
	public java.util.List<ShopmenuBorderGetListRowDoc> list;
}
