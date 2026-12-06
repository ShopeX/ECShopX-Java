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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员详情 salesPersonList 行（SalespersonListService.assembleRow 32 键；camel/snake 双命名并存）。
 * 证据：listForMember → listForSalemanShopList(companyId, uid, 100) 的 list 元素；child_count/children_count/promoter_id/role_name 为富化键；
 * storeInfo=店铺 13 键（loadStoreInfo，查无 → {name:""}）。
 */
@Schema(name = "MembersFrontMemberSalespersonRow", description = "导购行 32 键")
public class MembersFrontMemberSalespersonRowDoc {

	@Schema(description = "salesman_name（ShopSalesperson 域值/富化）", nullable = true)
	public String salesman_name;

	@Schema(description = "child_count（ShopSalesperson 域值/富化）", nullable = true)
	public Integer child_count;

	@Schema(description = "children_count（ShopSalesperson 域值/富化）", nullable = true)
	public Integer children_count;

	@Schema(description = "promoter_id（ShopSalesperson 域值/富化）", nullable = true)
	public Long promoter_id;

	@Schema(description = "salespersonId（ShopSalesperson 域值/富化）", nullable = true)
	public Long salespersonId;

	@Schema(description = "companyId（ShopSalesperson 域值/富化）", nullable = true)
	public Long companyId;

	@Schema(description = "店铺信息（13 键；查无 → {name:\"\"}）")
	public MembersFrontMemberStoreInfoDoc storeInfo;

	@Schema(description = "createdTime（ShopSalesperson 域值/富化）", nullable = true)
	public String createdTime;

	@Schema(description = "role_name（ShopSalesperson 域值/富化）", nullable = true)
	public String role_name;

	@Schema(description = "salespersonType（ShopSalesperson 域值/富化）", nullable = true)
	public String salespersonType;

	@Schema(description = "salesperson_id（ShopSalesperson 域值/富化）", nullable = true)
	public Long salesperson_id;

	@Schema(description = "company_id（ShopSalesperson 域值/富化）", nullable = true)
	public Long company_id;

	@Schema(description = "shop_id（ShopSalesperson 域值/富化）", nullable = true)
	public String shop_id;

	@Schema(description = "shop_name（ShopSalesperson 域值/富化）", nullable = true)
	public String shop_name;

	@Schema(description = "name（ShopSalesperson 域值/富化）", nullable = true)
	public String name;

	@Schema(description = "mobile（ShopSalesperson 域值/富化）", nullable = true)
	public String mobile;

	@Schema(description = "salesperson_type（ShopSalesperson 域值/富化）", nullable = true)
	public String salesperson_type;

	@Schema(description = "created_time（ShopSalesperson 域值/富化）", nullable = true)
	public String created_time;

	@Schema(description = "user_id（ShopSalesperson 域值/富化）", nullable = true)
	public Integer user_id;

	@Schema(description = "is_valid（ShopSalesperson 域值/富化）", nullable = true)
	public String is_valid;

	@Schema(description = "role（ShopSalesperson 域值/富化）", nullable = true)
	public String role;

	@Schema(description = "number（ShopSalesperson 域值/富化）", nullable = true)
	public String number;

	@Schema(description = "friend_count（ShopSalesperson 域值/富化）", nullable = true)
	public Integer friend_count;

	@Schema(description = "avatar（ShopSalesperson 域值/富化）", nullable = true)
	public String avatar;

	@Schema(description = "work_userid（ShopSalesperson 域值/富化）", nullable = true)
	public String work_userid;

	@Schema(description = "work_clear_userid（ShopSalesperson 域值/富化）", nullable = true)
	public String work_clear_userid;

	@Schema(description = "work_configid（ShopSalesperson 域值/富化）", nullable = true)
	public String work_configid;

	@Schema(description = "work_qrcode_configid（ShopSalesperson 域值/富化）", nullable = true)
	public String work_qrcode_configid;

	@Schema(description = "salesperson_job（ShopSalesperson 域值/富化）", nullable = true)
	public String salesperson_job;

	@Schema(description = "employee_status（ShopSalesperson 域值/富化）", nullable = true)
	public Integer employee_status;

	@Schema(description = "created（ShopSalesperson 域值/富化）", nullable = true)
	public Long created;

	@Schema(description = "updated（ShopSalesperson 域值/富化）", nullable = true)
	public Long updated;
}
