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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；确认结算成功信封（**标准 ApiResult**，StatementsController.comfirmStatement:188）。
 * data=确认后重查结算单行（恒 23 键，见 OrdersStatementRow）。
 * 角色语义（StatementsAdminComfirmStatementService.comfirmStatement:44-115）：
 * admin/staff → confirmed→done（statement_time）；distributor/merchant/supplier → ready→confirmed（confirm_time）；
 * 角色维度过滤：distributor → distributor_id、merchant → merchant_id、supplier → 按 operator_id 查 supplier.id；admin/staff 全租户。
 * 副作用：UPDATE statements 状态+时间（**无 @Transactional**，单条 UPDATE）；@ShopLog 非 GET 操作员日志（尽力而为）。
 * @Activated(routeAlias="statement.confirm.post")。
 */
@Schema(name = "OrdersStatementConfirmSuccessEnvelope")
public class OrdersStatementConfirmSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "确认后结算单（恒 23 键）")
	public OrdersStatementRowDoc data;
}