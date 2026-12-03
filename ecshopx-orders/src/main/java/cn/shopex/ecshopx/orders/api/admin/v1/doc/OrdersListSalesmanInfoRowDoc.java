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
 * 仅 OpenAPI 文档；订单列表行 salesman_info 元素（AdminOrderListSalespersonGetListMirror.enrichSalespersonRows，
 * 33 键 = putSalespersonFields 22 + salesman_name/child_count/children_count/promoter_id/salespersonId/companyId/
 * storeInfo/createdTime/role_name/salespersonType 11；name/mobile 解密；DataPass 遮罩时 name/mobile/salesman_name 脱敏）。
 * 类型证据 ShopSalesperson 域。
 */
@Schema(name = "OrdersListSalesmanInfoRow", description = "导购员信息（33 键，snake/camel 混合）")
public class OrdersListSalesmanInfoRowDoc {

	@Schema(description = "导购员 ID", example = "1")
	public Long salesperson_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（JSON 形态：数字或字符串）", example = "0")
	public Object shop_id;

	@Schema(description = "店铺名称", example = "示例店铺")
	public String shop_name;

	@Schema(description = "姓名（解密；遮罩时脱敏）", example = "张三")
	public String name;

	@Schema(description = "手机号（解密；遮罩时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "导购类型：admin 等", example = "admin")
	public String salesperson_type;

	@Schema(description = "创建时间（字符串）", example = "2023-11-01 12:00:00")
	public String created_time;

	@Schema(description = "用户 ID（null → 0）", example = "1")
	public Integer user_id;

	@Schema(description = "是否有效（\"true\"/\"false\" 字符串）", example = "true")
	public String is_valid;

	@Schema(description = "角色 ID（字符串）", example = "1")
	public String role;

	@Schema(description = "工号", example = "")
	public String number;

	@Schema(description = "好友数", example = "0")
	public Integer friend_count;

	@Schema(description = "头像", example = "")
	public String avatar;

	@Schema(description = "企微 userid", example = "")
	public String work_userid;

	@Schema(description = "企微明文 userid", example = "")
	public String work_clear_userid;

	@Schema(description = "企微联系配置 ID", example = "")
	public String work_configid;

	@Schema(description = "企微二维码配置 ID", example = "")
	public String work_qrcode_configid;

	@Schema(description = "职务", example = "")
	public String salesperson_job;

	@Schema(description = "在职状态：1 在职", example = "1")
	public Integer employee_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "导购姓名（=name；遮罩时脱敏）", example = "张三")
	public String salesman_name;

	@Schema(description = "企微好友数（int）", example = "0")
	public Integer child_count;

	@Schema(description = "下级推广员数", example = "0")
	public Integer children_count;

	@Schema(description = "推广员 ID（无 → 0）", example = "0")
	public Long promoter_id;

	@Schema(description = "导购员 ID（camel 重复键）", example = "1")
	public Long salespersonId;

	@Schema(description = "公司 ID（camel 重复键）", example = "1")
	public Long companyId;

	@Schema(description = "店铺信息（12 键：address/name/shop_code/mobile〔解密〕/contact〔解密〕/distributor_id/logo/hour/parent_distributor_id/lng/lat/is_distributor/is_default；无店铺 → {name:\"\"}）")
	public OrdersListSalesmanStoreInfoDoc storeInfo;

	@Schema(description = "创建时间（camel 重复键，字符串）", example = "2023-11-01 12:00:00")
	public String createdTime;

	@Schema(description = "角色名称（查无 → 「无角色」）", example = "无角色")
	public String role_name;

	@Schema(description = "导购类型（camel 重复键）", example = "admin")
	public String salespersonType;

	/** 店铺信息。证据：AdminOrderListSalespersonGetListMirror.toStoreInfoRow:283-302。 */
	@Schema(name = "OrdersListSalesmanStoreInfo")
	public static class OrdersListSalesmanStoreInfoDoc {

		@Schema(description = "地址（null → 空串）", example = "示例路 1 号")
		public String address;

		@Schema(description = "店铺名（null → 空串）", example = "示例店铺")
		public String name;

		@Schema(description = "店铺编码（null → 空串）", example = "S001")
		public String shop_code;

		@Schema(description = "手机号（解密）", example = "13800000000")
		public String mobile;

		@Schema(description = "联系人（解密）", example = "张三")
		public String contact;

		@Schema(description = "店铺 ID", example = "1")
		public Long distributor_id;

		@Schema(description = "logo（可 null）", example = "")
		public String logo;

		@Schema(description = "营业时间（null → 空串）", example = "")
		public String hour;

		@Schema(description = "父店铺 ID（shop_id，null → 0）", example = "0")
		public Long parent_distributor_id;

		@Schema(description = "经度（null → 空串）", example = "")
		public String lng;

		@Schema(description = "纬度（null → 空串）", example = "")
		public String lat;

		@Schema(description = "是否分销商：1/0（null 视为 1）", example = "1")
		public Integer is_distributor;

		@Schema(description = "是否默认店铺（null → 0）", example = "0")
		public Object is_default;
	}
}