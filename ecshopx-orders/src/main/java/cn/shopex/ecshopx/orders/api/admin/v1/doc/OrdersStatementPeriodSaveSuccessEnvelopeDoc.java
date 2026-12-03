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
 * 仅 OpenAPI 文档；保存结算周期成功信封（**标准 ApiResult**，StatementPeriodSettingController.saveSetting:121）。
 * data=保存后行（toApiRow:193-213，恒 7 键，与默认结算周期命中形态同构——复用 OrdersStatementPeriodDefaultData；
 * period 解码失败 → 422「结算周期格式错误」）。
 * 副作用：Upsert statement_period_setting（同维度更新/否则插入；**无 @Transactional**）+ 店铺信息 lookup；
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="statement.period.setting.set")。
 */
@Schema(name = "OrdersStatementPeriodSaveSuccessEnvelope")
public class OrdersStatementPeriodSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后设置行（恒 7 键，同 OrdersStatementPeriodDefaultData）")
	public OrdersStatementPeriodDefaultSuccessEnvelopeDoc.OrdersStatementPeriodDefaultDataDoc data;
}