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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；经销商列表行，对应运行时
 * {@code OperatorResponseAssembler.toStatusMap}（25 固定键，键序即下列顺序）。
 * mobile/contact/password 为库值原样（密文形态），非 dealer JWT 且 DataPass 屏蔽态时
 * mobile/contact 由 Controller 脱敏。
 */
@Schema(name = "AdapayDealerListRow", description = "经销商账号列表行（operators 25 键）")
public class AdapayDealerListRowDoc {

	@Schema(description = "账号 id（operators.operator_id）", example = "1")
	public Long operator_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "手机号（库值原样，密文形态；屏蔽态脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "员工账号名", nullable = true, example = "dealer01")
	public String login_name;

	@Schema(description = "名称", nullable = true, example = "示例经销商")
	public String username;

	@Schema(description = "头像", nullable = true)
	public String head_portrait;

	@Schema(description = "密码（库值原样，哈希/密文形态，非明文）", nullable = true)
	public String password;

	@Schema(description = "操作员类型（本接口恒 dealer）", example = "dealer")
	public String operator_type;

	@Schema(description = "eid", nullable = true)
	public String eid;

	@Schema(description = "passport uid", nullable = true)
	public String passport_uid;

	@Schema(description = "可选绑定 Shopex 登录账号", nullable = true)
	public String shopex_bind_account;

	@ArraySchema(
			arraySchema =
					@Schema(
							description =
									"管理的店铺 id 集合（库 JSON 数组解析；空/非数组/解析失败为 []）。"
											+ "元素为 JSON 原样（对象含 distributor_id 键或标量）"))
	public List<Object> distributor_ids;

	@ArraySchema(
			arraySchema = @Schema(description = "管理的门店 id 集合（库 JSON 数组解析；空/非法为 []）"))
	public List<Object> shop_ids;

	@Schema(description = "区域 id", example = "0")
	public Long regionauth_id;

	@Schema(description = "联系人姓名（库值原样，密文形态；屏蔽态脱敏）", nullable = true, example = "张三")
	public String contact;

	@Schema(
			description = "分账信息（库字符串原样透传，未解析；内容为 JSON 文本或 null）",
			nullable = true,
			example = "{\"dealer_proportion\":10,\"headquarters_proportion\":90}")
	public String split_ledger_info;

	@Schema(description = "adapay 子商户开户时间（Unix 秒字符串）", nullable = true, example = "1700000000")
	public String adapay_open_account_time;

	@Schema(description = "商户 id", example = "0")
	public Long merchant_id;

	@Schema(description = "经销商子账号父级 id（字符串）", nullable = true, example = "1")
	public String dealer_parent_id;

	@Schema(description = "是否经销商主账号：1 是 / 0 否", example = "1")
	public Integer is_dealer_main;

	@Schema(description = "是否店铺超级管理员：1 是 / 0 否", example = "0")
	public Integer is_distributor_main;

	@Schema(description = "是否商户端超级管理员：1 是 / 0 否", example = "0")
	public Integer is_merchant_main;

	@Schema(description = "是否禁用：1 是 / 0 否", example = "0")
	public Integer is_disable;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer updated;
}