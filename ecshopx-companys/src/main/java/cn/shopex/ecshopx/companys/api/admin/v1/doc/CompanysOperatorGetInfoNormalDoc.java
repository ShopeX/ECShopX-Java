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
 * 仅 OpenAPI 文档；普通账号分支 data（JWT source ≠ salesperson_workwechat）。
 * 基底为 OperatorsQueryService.getInfo 原始列（MyBatis 对 NULL 列可能整体缺键），
 * 经 {@code OperatorGetUserDataService}：camelCase 别名归并 snake_case、username 缺失回查、
 * 非 is_app 时 shop_ids/distributor_ids JSON 解码、is_app 真值时端口富化
 * （distributors/work_userid/role_data，见 {@code OperatorAdminAppDetailEnrichPortImpl}）、
 * country_code 语言切片（username/contact/split_ledger_info 替换 + *_lang 映射）、
 * password 非空即移除、logintype 取 JWT claim（缺省 admin）、supplier 追加 supplier_check_status、
 * 末尾 8 键 null 占位（eid/passport_uid/shopex_bind_account/head_portrait/contact/
 * adapay_open_account_time/dealer_parent_id/distributor_ids）。
 */
@Schema(name = "CompanysOperatorGetInfoNormal", description = "账号行 + 富化（is_app）+ 语言切片")
public class CompanysOperatorGetInfoNormalDoc {

	@Schema(description = "账号 ID（JWT operator_id 定位；原始列）", example = "3")
	public Long operator_id;

	@Schema(description = "租户 ID（JWT company_id）", example = "100")
	public Long company_id;

	@Schema(description = "手机号（原始列）", example = "13800000000")
	public String mobile;

	@Schema(description = "登录名（原始列）", example = "staff01")
	public String login_name;

	@Schema(description = "账号类型（admin / staff / distributor / dealer / merchant / supplier 等）", example = "staff")
	public String operator_type;

	@Schema(
			description =
					"密码（BCrypt 哈希）：legacyTruthy（非 null/非空/非 \"0\"）即移除，正常账号本键不出现；"
							+ "仅 null/空串/\"0\" 等假值时保留")
	public String password;

	@Schema(description = "是否禁用（tinyint(1)：通常布尔，亦可能 0/1）", example = "false")
	public Object is_disable;

	@Schema(description = "商户 ID（原始列，缺省 0）", example = "0")
	public Long merchant_id;

	@Schema(description = "姓名（缺失/空白时按 company+operator 回查 operators.username；语言切片可替换）", example = "店员甲")
	public String username;

	@Schema(description = "头像 URL（8 个 null 占位键之一）")
	public String head_portrait;

	@Schema(description = "区域权限 ID（原始列，缺省 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "联系方式（null 占位键；语言切片可替换）")
	public String contact;

	@Schema(description = "分账信息（原始 JSON 字符串；语言切片可替换）")
	public String split_ledger_info;

	@Schema(description = "Adapay 开户时间（字符串原样；null 占位键）")
	public String adapay_open_account_time;

	@Schema(description = "经销商父账号 ID（字符串原样；null 占位键）", example = "0")
	public String dealer_parent_id;

	@Schema(description = "是否经销商主账号（tinyint(1)：布尔或 0/1）", example = "false")
	public Object is_dealer_main;

	@Schema(description = "是否商户主账号（tinyint(1)：布尔或 0/1）", example = "false")
	public Object is_merchant_main;

	@Schema(description = "是否店铺主账号（tinyint(1)：布尔或 0/1）", example = "false")
	public Object is_distributor_main;

	@Schema(description = "ShopEx 通行证 UID（null 占位键）")
	public String passport_uid;

	@Schema(description = "ShopEx 绑定账号（null 占位键）")
	public String shopex_bind_account;

	@Schema(description = "企业 ID（null 占位键）")
	public String eid;

	@Schema(description = "创建时间（epoch 秒，原始列）", example = "1764000000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒，原始列）", example = "1764500000")
	public Integer updated;

	@Schema(
			description =
					"店铺 ID 列表（null 占位键）：原始 JSON 字符串解码——非 is_app 时保留 List/Map，"
							+ "标量/解析失败归 []；is_app 时由端口同规则解码；列缺失为 null")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> distributor_ids;

	@Schema(
			description =
					"门店 ID 列表（原始列，可缺键）：JSON 字符串解码为 List/Map，标量/解析失败归 []；非字符串原样")
	public Object shop_ids;

	@Schema(description = "登录类型（JWT logintype claim trim；空则 admin）", example = "staff")
	public String logintype;

	@Schema(description = "供应商审核状态（仅 logintype=supplier；operator_id 不可解析/≤0 或无记录归 0）", example = "0")
	public Integer supplier_check_status;

	@Schema(
			description =
					"姓名语言切片（条件键：存在翻译行时出现；动态键为语言标签 → 译文，如 {\"en-CN\":\"Staff A\"}）",
			example = "{\"en-CN\":\"Staff A\"}")
	public Object username_lang;

	@Schema(description = "联系方式语言切片（条件键；结构同 username_lang）")
	public Object contact_lang;

	@Schema(description = "分账信息语言切片（条件键；结构同 username_lang）")
	public Object split_ledger_info_lang;

	@Schema(description = "企业微信成员 ID（仅 is_app 真值；首个 distributor_work_wechat_rel.work_userid，无则空串）")
	public String work_userid;

	@Schema(description = "角色数据（仅 is_app 真值；元素见 CompanysOperatorGetInfoRoleRow；无账号行/无角色为 []）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorGetInfoRoleRowDoc.class))
	public List<Object> role_data;

	@Schema(
			description =
					"店铺明细（仅 is_app 真值；元素见 CompanysOperatorGetInfoStoreRow；"
							+ "distributor_ids 解析出的 ID 查店铺，admin 无 ID 时取公司前 100；"
							+ "含 0 ID 或 admin 时首位插入平台自营行 is_center=true）")
	@ArraySchema(schema = @Schema(implementation = CompanysOperatorGetInfoStoreRowDoc.class))
	public List<Object> distributors;

	@Schema(name = "CompanysOperatorGetInfoRoleRow")
	public static class CompanysOperatorGetInfoRoleRowDoc {

		@Schema(description = "角色 ID（按 role_id 升序）", example = "12")
		public Long role_id;

		@Schema(description = "租户 ID", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（distributor 非主账号时过滤为首个 distributor_id）", example = "129")
		public Long distributor_id;

		@Schema(description = "角色名", example = "普通员工")
		public String role_name;

		@Schema(description = "角色来源（缺省 platform）", example = "platform")
		public String role_source;

		@Schema(description = "权限映射（permission JSON 解码；空白/非法为 null）", example = "{\"shopmenu_alias_name\":[\"index\"]}")
		public Object permission;

		@Schema(description = "创建时间（epoch 秒）")
		public Integer created;

		@Schema(description = "更新时间（epoch 秒）")
		public Integer updated;
	}
}