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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更改企业员工成功信封，对应
 * {@code ApiResult.ok(OperatorsCommandService.updateOperator → OperatorResponseAssembler.toStatusMap)}：
 * data 25 键（is_* 布尔转 0/1；distributor_ids/shop_ids JSON 解析数组、空 []；password 为 bcrypt 库值）。
 */
@Schema(name = "CompanysEmployeeUpdateSuccessEnvelope")
public class CompanysEmployeeUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后账号（25 键）")
	public CompanysEmployeeUpdateDataDoc data;

	@Schema(name = "CompanysEmployeeUpdateData")
	public static class CompanysEmployeeUpdateDataDoc {

		@Schema(description = "员工账号 id", example = "2")
		public Long operator_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "手机号", nullable = true, example = "13800138000")
		public String mobile;

		@Schema(description = "登录名", nullable = true)
		public String login_name;

		@Schema(description = "姓名", nullable = true, example = "张三")
		public String username;

		@Schema(description = "头像", nullable = true)
		public String head_portrait;

		@Schema(description = "密码（bcrypt 库值原样）", nullable = true)
		public String password;

		@Schema(description = "账号类型（库值，本接口不修改）", example = "staff")
		public String operator_type;

		@Schema(description = "eid", nullable = true)
		public String eid;

		@Schema(description = "passport uid", nullable = true)
		public String passport_uid;

		@Schema(description = "shopex 绑定账号", nullable = true)
		public String shopex_bind_account;

		@Schema(description = "店铺关联（JSON 解析数组；空/非法 []）", example = "[]")
		public List<Object> distributor_ids;

		@Schema(description = "门店关联（JSON 解析数组；空/非法 []）", example = "[]")
		public List<Object> shop_ids;

		@Schema(description = "区域授权 id", nullable = true, example = "0")
		public Long regionauth_id;

		@Schema(description = "联系人", nullable = true)
		public String contact;

		@Schema(description = "分账配置", nullable = true)
		public String split_ledger_info;

		@Schema(description = "adapay 开户时间", nullable = true)
		public String adapay_open_account_time;

		@Schema(description = "商户 id", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(description = "经销商父账号 id", nullable = true)
		public String dealer_parent_id;

		@Schema(description = "是否经销商主账号（0/1）", example = "1")
		public Integer is_dealer_main;

		@Schema(description = "是否店铺主账号（0/1）", example = "0")
		public Integer is_distributor_main;

		@Schema(description = "是否商户主账号（0/1）", example = "0")
		public Integer is_merchant_main;

		@Schema(description = "是否禁用（0/1）", example = "0")
		public Integer is_disable;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，本次更新刷新）", nullable = true, example = "1700086400")
		public Integer updated;
	}
}