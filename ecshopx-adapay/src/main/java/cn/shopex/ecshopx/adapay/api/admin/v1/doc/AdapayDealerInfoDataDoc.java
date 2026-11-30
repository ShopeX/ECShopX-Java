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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；经销商详情 data（{@code DealerInfoService.dealerInfo}）。
 * 键集合随开户形态：无 adapay_member 记录时仅 basicInfo（+条件 split_ledger_info）；
 * person 形态为 member 25 键 + member_id + settle 6 条件键 + hf_audit_state/audit_state + basicInfo；
 * corp 形态另叠加 corp 34 键（member 键覆盖同名 corp 键，corp 的 audit_state/audit_desc 被移除，
 * attach_file 替换为私有下载 URL）。本 schema 列出全部已证实键并注明出现条件。
 */
@Schema(
		name = "AdapayDealerInfoData",
		description =
			"经销商详情（键集合随开户形态：未开户仅 basicInfo；person/corp 叠加会员与企业键；"
					+ "DataPass 屏蔽态下敏感键脱敏）")
public class AdapayDealerInfoDataDoc {

	// ── member 键（person 与 corp 形态均有；来源 adapay_member，覆盖同名 corp 键）──

	@Schema(description = "开户会员主键（adapay_member.id；corp 形态覆盖 corp.id）", example = "1")
	public Long id;

	@Schema(description = "AdaPay 应用 id", example = "app-x")
	public String app_id;

	@Schema(description = "租户公司 id", example = "1")
	public Long company_id;

	@Schema(description = "操作者 id（null → 0）", example = "1")
	public Long operator_id;

	@Schema(description = "操作者类型（本接口查询限定 dealer）", example = "dealer")
	public String operator_type;

	@Schema(description = "会员类型：person / corp", example = "corp")
	public String member_type;

	@Schema(description = "邮箱", example = "a@b.com")
	public String email;

	@Schema(description = "手机号（DataPass 屏蔽态脱敏）", example = "13800138000")
	public String tel_no;

	@Schema(description = "会员名称（DataPass 屏蔽态脱敏）", example = "示例科技有限公司")
	public String user_name;

	@Schema(description = "证件号（person 身份证 / corp 社会信用码；屏蔽态脱敏）", example = "91110000123456789X")
	public String cert_id;

	@Schema(
			description =
					"审核状态（展示映射：库值 0/A→A 待审核；B/C/D→B 失败；E→C 成功；其余→A）",
			example = "C")
	public String audit_state;

	@Schema(description = "审核结果描述（member 值；corp 同名键被移除）", example = "审核通过")
	public String audit_desc;

	@Schema(description = "性别", example = "")
	public String gender;

	@Schema(description = "昵称", example = "")
	public String nickname;

	@Schema(description = "所在地（member.location）", example = "北京市东城区示例路1号")
	public String location;

	@Schema(description = "是否有效", example = "true")
	public Boolean valid;

	@Schema(description = "是否已开户", example = "true")
	public Boolean is_created;

	@Schema(description = "是否有更新提交（null → 0）", example = "0")
	public Integer is_update;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "交易状态：pending / succeeded / failed", example = "")
	public String status;

	@Schema(description = "错误描述", example = "")
	public String error_info;

	@Schema(description = "是否短信通知（null → 空串）", example = "1")
	public String is_sms;

	@Schema(description = "证件类型", example = "")
	public String cert_type;

	@Schema(description = "父 id（null → 0）", example = "0")
	public Long pid;

	@Schema(description = "原始审核状态（映射前库值：0/A/B/C/D/E）", example = "E")
	public String hf_audit_state;

	// ── settle 条件键（存在 adapay_settle_account 记录才出现）──

	@Schema(description = "AdaPay 结算账户 id（条件键：有结算账户记录才出现）", example = "local_settle_account")
	public String settle_account_id;

	@Schema(description = "结算银行卡号（条件键；屏蔽态脱敏）", example = "622200")
	public String bank_card_id;

	@Schema(description = "结算银行卡户名（条件键；屏蔽态脱敏）", example = "示例科技有限公司")
	public String bank_card_name;

	@Schema(description = "结算证件号（条件键；屏蔽态脱敏）", example = "110101199001011234")
	public String bank_cert_id;

	@Schema(description = "结算预留手机号（条件键；屏蔽态脱敏）", example = "13800138000")
	public String bank_tel_no;

	@Schema(description = "结算银行名称（条件键）", example = "中国工商银行")
	public String bank_name;

	// ── person 专属 ──

	@Schema(description = "会员主键别名（仅 person 形态出现，值同 id）", example = "1")
	public Long member_id;

	// ── corp 专属（member_type=corp 且存在 corp 记录才出现；同名键被 member 值覆盖）──

	@Schema(description = "请求订单号（corp）", example = "20231127120000123456")
	public String order_no;

	@Schema(description = "经销商 id（corp，null → 0）", example = "0")
	public Long dealer_id;

	@Schema(description = "店铺 id（corp，null → 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "企业名称（corp）", example = "示例科技有限公司")
	public String name;

	@Schema(description = "省份编码（corp）", example = "0011")
	public String prov_code;

	@Schema(description = "地区编码（corp）", example = "1100")
	public String area_code;

	@Schema(description = "统一社会信用码（corp）", example = "91110000123456789X")
	public String social_credit_code;

	@Schema(description = "统一社会信用证有效期（corp）", example = "20991231")
	public String social_credit_code_expires;

	@Schema(description = "经营范围（corp）", example = "软件开发与销售")
	public String business_scope;

	@Schema(description = "法人姓名（corp；屏蔽态脱敏）", example = "李四")
	public String legal_person;

	@Schema(description = "法人身份证号（corp；屏蔽态脱敏）", example = "110101199001011234")
	public String legal_cert_id;

	@Schema(description = "法人身份证有效期（corp）", example = "20991231")
	public String legal_cert_id_expires;

	@Schema(description = "法人手机号（corp）", example = "13800138000")
	public String legal_mp;

	@Schema(description = "企业地址（corp）", example = "北京市东城区示例路1号")
	public String address;

	@Schema(description = "邮编（corp）", example = "100000")
	public String zip_code;

	@Schema(description = "企业电话（corp，拼写 telphone）", example = "010-12345678")
	public String telphone;

	@Schema(
			description =
					"附件（corp；路径非空时为私有下载 URL 3600 秒，否则为存储路径原值；URL 生成失败报"
							+ "「附件地址生成失败」）",
			example = "https://example.com/storage/adapay/1/1700000000/0123456789abcdef0123456789abcdef.zip")
	public String attach_file;

	@Schema(description = "附件文件名（corp）", example = "attach.zip")
	public String attach_file_name;

	@Schema(description = "确认函附件路径（corp）", example = "")
	public String confirm_letter_file;

	@Schema(description = "确认函附件文件名（corp）", example = "")
	public String confirm_letter_file_name;

	@Schema(description = "银行代码（corp）", example = "01020000")
	public String bank_code;

	@Schema(description = "银行账户类型：1-对公；2-对私（corp）", example = "1")
	public String bank_acct_type;

	@Schema(description = "银行卡号（corp；屏蔽态脱敏）", example = "622200")
	public String card_no;

	@Schema(description = "银行卡户名（corp；屏蔽态脱敏）", example = "示例科技有限公司")
	public String card_name;

	@Schema(
			description = "地区展示名「省名-市名」（corp；编号查无报「地区编号不存在」；person 形态 basicInfo.area 取此值或空串）",
			example = "北京市-北京市")
	public String area;

	// ── 通用尾部键 ──

	@Schema(
			description =
					"分账配置（条件键：operators.split_ledger_info 非空才出现；JSON 解析失败为 null）。"
							+ "固定键 dealer_proportion / headquarters_proportion（百分比数值，合计≤100，"
							+ "来源 AdapaySubMerchantSaveSplitLedgerService.validateProportions）；其余键透传",
			nullable = true,
			example = "{\"dealer_proportion\":10,\"headquarters_proportion\":90}")
	public Object split_ledger_info;

	@Schema(
			description =
					"基础信息：操作者查无为 []（空数组）；存在时为对象 {name,contact,email,tel_no,area}"
							+ "（name=operators.username；contact 屏蔽态脱敏；email/tel_no/area 取详情同名键，缺省空串）",
			example = "{\"name\":\"dealer01\",\"contact\":\"张三\",\"email\":\"a@b.com\","
					+ "\"tel_no\":\"13800138000\",\"area\":\"北京市-北京市\"}")
	public Object basicInfo;
}