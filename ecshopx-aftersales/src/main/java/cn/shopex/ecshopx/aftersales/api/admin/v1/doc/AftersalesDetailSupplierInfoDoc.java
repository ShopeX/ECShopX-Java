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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后详情 supplier_info（{@code OperatorInfoReadPortImpl.getInfo} →
 * {@code OperatorsMapper.selectInfo} operatorColumns 25 列原样，MyBatis map 行；
 * distributor_ids/shop_ids 为库内 JSON 字符串原样，未做 OperatorResponseAssembler 解析）。
 * supplier_id≤0 时外层键不存在；>0 但查无（operators 无该 supplier 行）时为 {}。
 */
@Schema(name = "AftersalesDetailSupplierInfo", description = "供应商操作员信息（operators 25 列原样；查无为 {}）")
public class AftersalesDetailSupplierInfoDoc {

	@Schema(description = "操作员 id", example = "2")
	public Long operator_id;

	@Schema(description = "手机号", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "登录名", nullable = true, example = "supplier01")
	public String login_name;

	@Schema(description = "操作员类型（本查询限定 supplier）", example = "supplier")
	public String operator_type;

	@Schema(description = "密码（库值原样输出，通常 null）", nullable = true)
	public String password;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "是否禁用（库值原样）", nullable = true, example = "false")
	public Boolean is_disable;

	@Schema(description = "商户 id", nullable = true, example = "0")
	public Long merchant_id;

	@Schema(description = "店铺 id 集合（JSON 字符串原样）", nullable = true, example = "[]")
	public String distributor_ids;

	@Schema(description = "门店 id 集合（JSON 字符串原样）", nullable = true, example = "[]")
	public String shop_ids;

	@Schema(description = "名称", nullable = true, example = "示例供应商")
	public String username;

	@Schema(description = "头像", nullable = true)
	public String head_portrait;

	@Schema(description = "区域权限 id", nullable = true, example = "0")
	public Long regionauth_id;

	@Schema(description = "联系人", nullable = true, example = "张三")
	public String contact;

	@Schema(description = "分账信息（库值原样）", nullable = true)
	public String split_ledger_info;

	@Schema(description = "adapay 开户时间（Unix 秒字符串）", nullable = true)
	public String adapay_open_account_time;

	@Schema(description = "经销商父账号 id", nullable = true)
	public String dealer_parent_id;

	@Schema(description = "是否经销商主账号", nullable = true, example = "false")
	public Boolean is_dealer_main;

	@Schema(description = "是否商户主账号", nullable = true, example = "false")
	public Boolean is_merchant_main;

	@Schema(description = "是否店铺主账号", nullable = true, example = "false")
	public Boolean is_distributor_main;

	@Schema(description = "passport uid", nullable = true)
	public String passport_uid;

	@Schema(description = "shopex 绑定账号", nullable = true)
	public String shopex_bind_account;

	@Schema(description = "eid", nullable = true)
	public String eid;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer updated;
}