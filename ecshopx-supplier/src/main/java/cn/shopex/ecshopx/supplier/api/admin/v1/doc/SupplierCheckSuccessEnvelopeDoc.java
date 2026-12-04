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
 * 仅 OpenAPI 文档；审核供应商成功信封（标准 ApiResult）。data=行对象（15 键）或 true（无匹配行）。
 * 副作用：UPDATE supplier SET is_check/audit_remark/modify_time WHERE company_id+id（单语句，无显式事务）。
 * POST 触发 @ShopLog。@Activated(routeAlias="supplier.check_supplier")。
 */
@Schema(name = "SupplierCheckSuccessEnvelope")
public class SupplierCheckSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后行（15 键）或 true（无匹配行）",
			oneOf = {SupplierCheckRowDoc.class, Boolean.class})
	public Object data;
}
