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
 * 仅 OpenAPI 文档；供应商入驻成功信封（标准 ApiResult）。data=行恒 15 键（复用 SupplierCheckRow 结构；
 * **is_check 恒 0（新建与覆盖更新均重置待审核）**；add_time/modify_time Carbon 对象）。
 * 副作用：INSERT supplier（新建，is_check=0/audit_remark/adapay_mch_id/wx_openid=null）+ 多语言写表
 * （supplier_name/contact/business_license/bank_name 四字段，请求语言分表）；或 UPDATE 既有行（重置 is_check=0，modify_time=now）。
 * **方法无 @Transactional**。POST 触发 @ShopLog。@Activated(routeAlias="supplier.register")。
 */
@Schema(name = "SupplierRegisterSuccessEnvelope")
public class SupplierRegisterSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入驻/更新后行（恒 15 键，is_check=0）")
	public SupplierCheckRowDoc data;
}
