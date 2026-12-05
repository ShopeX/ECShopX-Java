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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；自配送员账号行（operatorToResponseRow 24 键 + role_data 恒 1 + self_delivery 合并条件 7 键（distributor_id/shop_id/staff_attribute/staff_no/staff_type/payment_method/payment_fee；created/updated 覆盖既有键）+ 条件 *_lang 3 种）。
 * mobile/contact DB 加密原样、password 哈希原样透出（安全怪癖如实记录）。
 */
@Schema(name = "DistributionSelfDeliveryStaffRow", description = "自配送员账号行（25 固定键 + 条件合并/语言键）")
public class DistributionSelfDeliveryStaffRowDoc {

@Schema(description = "操作员 id", example = "1")
	public Long operator_id;

@Schema(description = "手机号（**DB 加密原样**）", nullable = true)
	public String mobile;

@Schema(description = "登录名", example = "staff01")
	public String login_name;

@Schema(description = "密码（**DB 哈希原样透出**）", nullable = true)
	public String password;

@Schema(description = "员工 eid", nullable = true)
	public String eid;

@Schema(description = "passport uid", nullable = true)
	public Long passport_uid;

@Schema(description = "恒 self_delivery_staff", example = "self_delivery_staff")
	public String operator_type;

@Schema(description = "门店 id JSON 数组（非法 → []）", nullable = true)
	public Object shop_ids;

@Schema(description = "店铺 id JSON 对象数组（元素含 distributor_id；非法 → []）", nullable = true)
	public Object distributor_ids;

@Schema(description = "企业 id", example = "11")
	public Long company_id;

@Schema(description = "姓名（语言覆盖）", example = "张三")
	public String username;

@Schema(description = "头像", nullable = true)
	public String head_portrait;

@Schema(description = "区域授权 id", nullable = true)
	public Long regionauth_id;

@Schema(description = "分账信息（语言覆盖字段）", nullable = true)
	public String split_ledger_info;

@Schema(description = "联系人（加密原样；语言覆盖）", nullable = true)
	public String contact;

@Schema(description = "禁用状态", nullable = true)
	public String is_disable;

@Schema(description = "adapay 开户时间", nullable = true)
	public Object adapay_open_account_time;

@Schema(description = "经销商父 id", nullable = true)
	public Long dealer_parent_id;

@Schema(description = "经销商主账号", nullable = true)
	public Boolean is_dealer_main;

@Schema(description = "创建时间（self_delivery 行存在时被其 created 覆盖）", example = "1767225600")
	public Long created;

@Schema(description = "更新时间（同上覆盖）", example = "1767225600")
	public Long updated;

@Schema(description = "商户 id", nullable = true)
	public Long merchant_id;

@Schema(description = "商户主账号", nullable = true)
	public Boolean is_merchant_main;

@Schema(description = "店铺主账号", nullable = true)
	public Boolean is_distributor_main;

@Schema(description = "角色数组（恒存在；8 键行，无角色 []）")
	@ArraySchema(schema = @Schema(implementation = DistributionSelfDeliveryRoleRowDoc.class))
	public List<Object> role_data;

@Schema(description = "主店铺 id（self_delivery 行存在时追加/覆盖）")
	public Integer distributor_id;

@Schema(description = "门店 id（同上）")
	public Integer shop_id;

@Schema(description = "员工属性")
	public String staff_attribute;

@Schema(description = "工号")
	public String staff_no;

@Schema(description = "员工类型")
	public String staff_type;

@Schema(description = "结算方式")
	public String payment_method;

@Schema(description = "结算费用（分）")
	public Integer payment_fee;

@Schema(description = "username 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现，主字段同时被覆盖）")
	public Object username_lang;

@Schema(description = "contact 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现，主字段同时被覆盖）")
	public Object contact_lang;

@Schema(description = "split_ledger_info 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现，主字段同时被覆盖）")
	public Object split_ledger_info_lang;
}
