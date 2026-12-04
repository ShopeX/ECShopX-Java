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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公司物流列表行（恒 13 键：logistics 全表 11 列 + id/company_id〔本租户+店铺+供应商关联命中才有值，否则 null〕）。
 */
@Schema(name = "CompanysLogisticsListRow")
public class CompanysLogisticsListRowDoc {

	@Schema(description = "物流公司 id（superadmin logistics 全表）", example = "1")
	public Integer corp_id;

	@Schema(description = "公司编码")
	public String corp_code;

	@Schema(description = "快递 100 编码")
	public String kuaidi_code;

	@Schema(description = "全名")
	public String full_name;

	@Schema(description = "公司名")
	public String corp_name;

	@Schema(description = "排序", nullable = true)
	public Object order_sort;

	@Schema(description = "自定义标记", nullable = true)
	public Object custom;

	@Schema(description = "创建时间", nullable = true)
	public Object created;

	@Schema(description = "更新时间", nullable = true)
	public Object updated;

	@Schema(description = "电话", nullable = true)
	public Object phone;

	@Schema(description = "logo", nullable = true)
	public Object logo;

	@Schema(description = "关联行 id（**未启用 → null**）", nullable = true)
	public Object id;

	@Schema(description = "公司 id（**未启用 → null**；启用 → 关联行 company_id）", nullable = true)
	public Object company_id;
}
