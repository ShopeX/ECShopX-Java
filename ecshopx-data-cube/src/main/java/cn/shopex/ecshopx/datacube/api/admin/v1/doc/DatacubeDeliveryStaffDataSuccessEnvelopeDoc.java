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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；配送员统计列表成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", result))}（DeliveryStaffDataController:137），
 * result 恒 2 键 total_count（**Long**）+ list（{@code AdminDeliveryStaffDataListService.getDeliveryStaffDataList}:71-144）。
 * 行恒 34 键：24 运营者列（putOperatorColumns:146-171）+ role_data（角色行 8 键）+ 5 配送员扩展列
 * （staff_no/payment_method/payment_fee/staff_type/staff_attribute，无扩展行时恒 null）+ 4 聚合计数
 * （user_count/order_count/total_fee_count/self_delivery_fee_count，null 归 0）。
 * is_sort 真值时 list 按 self_delivery_fee_count 倒序。mobile 经 SensitiveFieldEncryptor 解密透出。
 */
@Schema(name = "DatacubeDeliveryStaffDataSuccessEnvelope")
public class DatacubeDeliveryStaffDataSuccessEnvelopeDoc {

	@Schema(description = "统计数据（Dingo 信封，仅 data 键）")
	public DatacubeDeliveryStaffDataDataDoc data;

	@Schema(name = "DatacubeDeliveryStaffDataData")
	public static class DatacubeDeliveryStaffDataDataDoc {

		@Schema(description = "全量条数（**Long**；count=0 时 list=[]）", example = "1")
		public Long total_count;

		@Schema(description = "配送员统计行（is_sort 真值时按 self_delivery_fee_count 倒序）")
		public List<DatacubeDeliveryStaffDataRowDoc> list;
	}

	@Schema(name = "DatacubeDeliveryStaffDataRow", description = "配送员统计行（恒 34 键）")
	public static class DatacubeDeliveryStaffDataRowDoc {

		@Schema(description = "运营者 id", example = "1")
		public Long operator_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "手机号（解密后透出，可 null）", example = "13800000000")
		public String mobile;

		@Schema(description = "登录名（可 null）", example = "staff01")
		public String login_name;

		@Schema(description = "运营者类型（缺省 admin）", example = "self_delivery_staff")
		public String operator_type;

		@Schema(description = "密码（哈希，原样透出，可 null）")
		public String password;

		@Schema(description = "eid（可 null）")
		public String eid;

		@Schema(description = "passport_uid（可 null）")
		public String passport_uid;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;

		@Schema(
				description = "分销员 id 列表（distributor_ids JSON 解码；元素含 distributor_id，其余键透传；空/解析失败 → []）",
				example = "[{\"distributor_id\":1}]")
		public List<Object> distributor_ids;

		@Schema(description = "店铺 ids（原始字符串，可 null）")
		public String shop_ids;

		@Schema(description = "用户名（可 null）", example = "张三")
		public String username;

		@Schema(description = "头像（可 null）")
		public String head_portrait;

		@Schema(description = "区域权限 id（缺省 0）", example = "0")
		public Long regionauth_id;

		@Schema(description = "联系方式（可 null）")
		public String contact;

		@Schema(description = "分账信息（原始字符串，可 null）")
		public String split_ledger_info;

		@Schema(description = "是否禁用（缺省 false）", example = "false")
		public Boolean is_disable;

		@Schema(description = "adapay 开户时间（原始字符串，可 null）")
		public String adapay_open_account_time;

		@Schema(description = "经销商父 id（原始字符串，可 null）")
		public String dealer_parent_id;

		@Schema(description = "是否经销商主账号（缺省 true）", example = "true")
		public Boolean is_dealer_main;

		@Schema(description = "商户 id（缺省 0）", example = "0")
		public Long merchant_id;

		@Schema(description = "是否商户主账号（缺省 false）", example = "false")
		public Boolean is_merchant_main;

		@Schema(description = "是否分销员主账号（缺省 false）", example = "false")
		public Boolean is_distributor_main;

		@Schema(description = "角色数据（角色行 8 键；无角色 → []）")
		public List<DatacubeDeliveryStaffRoleRowDoc> role_data;

		@Schema(description = "配送员工号（无扩展行恒 null）")
		public String staff_no;

		@Schema(description = "结算方式（无扩展行恒 null；缺省 order）", example = "order")
		public String payment_method;

		@Schema(description = "结算费用（无扩展行恒 null；缺省 0）", example = "0")
		public Integer payment_fee;

		@Schema(description = "配送员类型（无扩展行恒 null；缺省 distributor）", example = "distributor")
		public String staff_type;

		@Schema(description = "配送员属性（无扩展行恒 null；缺省 full_time）", example = "full_time")
		public String staff_attribute;

		@Schema(description = "用户数（聚合，null 归 0）", example = "0")
		public Long user_count;

		@Schema(description = "订单数（聚合，null 归 0）", example = "0")
		public Long order_count;

		@Schema(description = "总配送费（聚合 BigDecimal→Long，null 归 0）", example = "0")
		public Long total_fee_count;

		@Schema(description = "自配送费（聚合 BigDecimal→Long，null 归 0；is_sort 排序键）", example = "0")
		public Long self_delivery_fee_count;
	}

	@Schema(name = "DatacubeDeliveryStaffRoleRow", description = "角色行（恒 8 键，roleToRow:194-205）")
	public static class DatacubeDeliveryStaffRoleRowDoc {

		@Schema(description = "角色 id", example = "1")
		public Long role_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "分销员 id（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "角色名（可 null）", example = "配送员")
		public String role_name;

		@Schema(description = "角色来源（缺省 platform）", example = "platform")
		public String role_source;

		@Schema(description = "权限（permission JSON 解码为对象，键运行时决定、透传；空/解析失败 → null）", example = "{}")
		public Object permission;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;
	}
}