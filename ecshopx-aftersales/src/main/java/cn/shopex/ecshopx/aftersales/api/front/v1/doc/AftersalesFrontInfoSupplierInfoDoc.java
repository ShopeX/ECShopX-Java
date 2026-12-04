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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；supplier_info（条件键：主表 supplier_id≠0；OperatorsMapper.selectInfo 25 列直出（含 **password**）；无行 → {}）。
 */
@Schema(name = "AftersalesFrontInfoSupplierInfo")
public class AftersalesFrontInfoSupplierInfoDoc {

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object operator_id;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object mobile;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object login_name;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object operator_type;

	@Schema(description = "**password 哈希明文透出**", nullable = true)
	public Object password;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object company_id;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object is_disable;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object merchant_id;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object distributor_ids;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object shop_ids;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object username;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object head_portrait;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object regionauth_id;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object contact;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object split_ledger_info;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object adapay_open_account_time;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object dealer_parent_id;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object is_dealer_main;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object is_merchant_main;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object is_distributor_main;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object passport_uid;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object shopex_bind_account;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object eid;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object created;

	@Schema(description = "operators 表列原值（selectInfo SQL 直出，可 null）", nullable = true)
	public Object updated;
}
