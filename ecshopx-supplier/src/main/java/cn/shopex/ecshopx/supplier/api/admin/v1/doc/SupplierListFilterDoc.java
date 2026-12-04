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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；供应商列表 filter 回显（恒 company_id；命中过滤时追加 supplier_name|like/mobile|like/is_check（截断取整后的 Long））。
 */
@Schema(name = "SupplierListFilter")
public class SupplierListFilterDoc {

	@Schema(description = "公司ID（JWT）", example = "1")
	public Long company_id;

	@Schema(description = "供应商名称模糊值（**条件键**：supplier_name 提供时）", example = "示例")
	public String supplier_name_like;

	@Schema(description = "手机号模糊值（**条件键**：mobile 提供时；实际键名 mobile|like）", example = "137")
	public String mobile_like;

	@Schema(description = "审核状态过滤值（**条件键**：is_check 数字可解析时；截断取整）", example = "1")
	public Long is_check;
}
