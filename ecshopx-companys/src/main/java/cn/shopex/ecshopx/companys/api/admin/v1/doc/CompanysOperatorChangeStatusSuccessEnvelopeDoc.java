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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；修改账号状态成功信封，对应
 * {@code ApiResult.ok(Map.of("status", OperatorResponseAssembler.toStatusMap(persisted)))}：
 * data 恒 1 键 status，status 为 UPDATE 后重读的账号行恒 25 键。
 */
@Schema(name = "CompanysOperatorChangeStatusSuccessEnvelope")
public class CompanysOperatorChangeStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "状态修改结果（恒 1 键 status）")
	public CompanysOperatorChangeStatusDataDoc data;

	@Schema(name = "CompanysOperatorChangeStatusData")
	public static class CompanysOperatorChangeStatusDataDoc {

		@Schema(description = "更新后的账号行（恒 25 键，CompanysOperatorChangeStatusRow）")
		public CompanysOperatorChangeStatusRowDoc status;
	}

	@Schema(name = "CompanysOperatorChangeStatusRow")
	public static class CompanysOperatorChangeStatusRowDoc {

		@Schema(description = "账号 ID（入参 operator_id）", example = "2")
		public Long operator_id;

		@Schema(description = "租户 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "手机号（operators.mobile）", example = "13800000000")
		public String mobile;

		@Schema(description = "登录名（operators.login_name）", example = "staff01")
		public String login_name;

		@Schema(description = "姓名（operators.username）", example = "店员甲")
		public String username;

		@Schema(description = "头像 URL（operators.head_portrait）")
		public String head_portrait;

		@Schema(description = "密码（BCrypt 哈希，原样返回，非明文）", example = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy")
		public String password;

		@Schema(
				description = "账号类型（admin / staff / distributor / dealer / merchant / supplier / agent / self_delivery_staff）",
				example = "staff")
		public String operator_type;

		@Schema(description = "企业 ID（operators.eid）")
		public String eid;

		@Schema(description = "ShopEx 通行证 UID（operators.passport_uid）")
		public String passport_uid;

		@Schema(description = "ShopEx 绑定账号（operators.shopex_bind_account）")
		public String shopex_bind_account;

		@Schema(description = "店铺 ID 列表（operators.distributor_ids JSON 数组解析；null/空白/非法为 []）")
		@ArraySchema(schema = @Schema(type = "object"))
		public List<Object> distributor_ids;

		@Schema(description = "门店 ID 列表（operators.shop_ids JSON 数组解析；null/空白/非法为 []）")
		@ArraySchema(schema = @Schema(type = "object"))
		public List<Object> shop_ids;

		@Schema(description = "区域权限 ID（operators.regionauth_id，缺省 0）", example = "0")
		public Long regionauth_id;

		@Schema(description = "联系方式（operators.contact）")
		public String contact;

		@Schema(description = "分账信息（operators.split_ledger_info，JSON 字符串原样）")
		public String split_ledger_info;

		@Schema(description = "Adapay 开户时间（operators.adapay_open_account_time，字符串原样）")
		public String adapay_open_account_time;

		@Schema(description = "商户 ID（operators.merchant_id，缺省 0）", example = "0")
		public Long merchant_id;

		@Schema(description = "经销商父账号 ID（operators.dealer_parent_id，字符串原样）", example = "0")
		public String dealer_parent_id;

		@Schema(description = "是否经销商主账号（0/1）", example = "0")
		public Integer is_dealer_main;

		@Schema(description = "是否店铺主账号（0/1）", example = "0")
		public Integer is_distributor_main;

		@Schema(description = "是否商户主账号（0/1）", example = "0")
		public Integer is_merchant_main;

		@Schema(description = "禁用状态（更新后重读：1=禁用，0=启用）", example = "1")
		public Integer is_disable;

		@Schema(description = "创建时间（epoch 秒）", example = "1764000000")
		public Integer created;

		@Schema(description = "更新时间（epoch 秒；本次 UPDATE 写入当前时间）", example = "1764500000")
		public Integer updated;
	}
}