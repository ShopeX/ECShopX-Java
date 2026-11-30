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
 * 仅 OpenAPI 文档；获取个人用户对象 data（{@code AdapayMemberGetService.get}）。
 * 键集合随 JWT 有效身份与开户形态：
 * dealer → DealerInfoService.dealerInfo 形态（见 AdapayDealerInfoData，另加 audit_desc_1/2 条件键）；
 * distributor/其他 → member 25 键 + member_id + settle 6 条件键 + hf_audit_state + basicInfo；
 * corp 会员另叠加 corp 34 键（member 覆盖同名）。查无会员仅 basicInfo。
 * is_update truthy 且 corp 时按最新修改日志（A 态）覆盖 20 个资料键；audit_desc 含 ### 时拆
 * audit_desc_1/audit_desc_2。本 schema 列出全部已证实键并注明出现条件。
 */
@Schema(
		name = "AdapayMemberGetData",
		description =
			"个人/开户用户详情（键集合随身份与形态；dealer 身份返回经销商详情形态，参见 AdapayDealerInfoData）")
public class AdapayMemberGetDataDoc {

	// ── member 25 键 ──

	@Schema(description = "开户会员主键（adapay_member.id；corp 形态覆盖 corp.id）", example = "1")
	public Long id;

	@Schema(description = "AdaPay 应用 id", example = "app-x")
	public String app_id;

	@Schema(description = "所在地（member.location）", nullable = true)
	public String location;

	@Schema(description = "租户公司 id", example = "1")
	public Long company_id;

	@Schema(description = "父 id", nullable = true, example = "0")
	public Long pid;

	@Schema(description = "是否有更新提交（truthy 时触发修改日志覆盖）", nullable = true, example = "0")
	public Integer is_update;

	@Schema(description = "操作者 id", example = "1")
	public Integer operator_id;

	@Schema(description = "操作者类型（有效身份）", example = "distributor")
	public String operator_type;

	@Schema(description = "邮箱", nullable = true, example = "a@b.com")
	public String email;

	@Schema(description = "会员类型：person / corp", example = "person")
	public String member_type;

	@Schema(description = "性别", nullable = true)
	public String gender;

	@Schema(description = "昵称", nullable = true)
	public String nickname;

	@Schema(description = "手机号", nullable = true, example = "13800138000")
	public String tel_no;

	@Schema(description = "姓名", nullable = true, example = "李四")
	public String user_name;

	@Schema(description = "证件类型（缺省 00 身份证）", nullable = true, example = "00")
	public String cert_type;

	@Schema(description = "证件号", nullable = true, example = "110101199001011234")
	public String cert_id;

	@Schema(description = "是否短信提醒", nullable = true, example = "1")
	public String is_sms;

	@Schema(
			description =
					"审核状态展示码（库值 0/A→A；B/C/D→B；E→C；其余→A）；is_update+corp 时被修改日志"
							+ " audit_state（A/B/C/D 原值）覆盖",
			example = "C")
	public String audit_state;

	@Schema(description = "审核描述；B/C/D 修改日志态时被日志 audit_desc 覆盖", nullable = true, example = "审核通过")
	public String audit_desc;

	@Schema(description = "交易状态", nullable = true)
	public String status;

	@Schema(description = "错误描述", nullable = true)
	public String error_info;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "是否可进入结算中心", nullable = true, example = "true")
	public Boolean valid;

	@Schema(description = "是否已开户", nullable = true, example = "true")
	public Boolean is_created;

	@Schema(description = "原始审核状态（映射前库值）", example = "E")
	public String hf_audit_state;

	@Schema(description = "会员主键别名（person / corp 无 corp 记录时出现，值同 id）", example = "1")
	public Long member_id;

	// ── settle 6 条件键 ──

	@Schema(description = "AdaPay 结算账户 id（条件键：有结算账户记录才出现；null → 空串）", example = "local_settle_account")
	public String settle_account_id;

	@Schema(description = "结算银行卡号（条件键）", example = "622200")
	public String bank_card_id;

	@Schema(description = "结算银行卡户名（条件键）", example = "李四")
	public String bank_card_name;

	@Schema(description = "结算证件号（条件键）", example = "110101199001011234")
	public String bank_cert_id;

	@Schema(description = "结算预留手机号（条件键）", example = "13800138000")
	public String bank_tel_no;

	@Schema(description = "结算银行名称（条件键）", example = "中国工商银行")
	public String bank_name;

	// ── corp 专属条件键（member_type=corp 且有 corp 记录；member 同名键覆盖）──

	@Schema(description = "请求订单号（corp）", example = "20231127120000123456")
	public String order_no;

	@Schema(description = "经销商 id（corp）", example = "0")
	public Long dealer_id;

	@Schema(description = "店铺 id（corp）", example = "0")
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

	@Schema(description = "法人姓名（corp）", example = "李四")
	public String legal_person;

	@Schema(description = "法人身份证号（corp）", example = "110101199001011234")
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
			description = "附件（corp；非空时为私有下载 URL 3600 秒，生成失败报「附件地址生成失败」；空为原值/空串）",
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

	@Schema(description = "银行账户类型 1 对公 / 2 对私（corp）", example = "2")
	public String bank_acct_type;

	@Schema(description = "银行卡号（corp）", example = "622200")
	public String card_no;

	@Schema(description = "银行卡户名（corp）", example = "李四")
	public String card_name;

	@Schema(description = "地区展示名「省名-市名」（corp；编号查无报「地区编号不存在」）", example = "北京市-北京市")
	public String area;

	// ── audit_desc 拆分条件键 ──

	@Schema(description = "审核描述首段（条件键：audit_desc 非空白才出现；按 ### 拆分）", example = "审核通过")
	public String audit_desc_1;

	@Schema(description = "审核描述次段（条件键；无 ### 时空串）", example = "")
	public String audit_desc_2;

	// ── basicInfo ──

	@Schema(
			description =
					"基础信息：非 distributor 身份恒 []；distributor 身份为店铺对象"
							+ " {name,contact,hour,is_ziti,auto_sync_goods,is_delivery,is_dada,area(省 - 市),"
							+ "split_ledger_info(JSON 解析或原字符串/null),email,tel_no}"
							+ "（店铺查无为 {}；email/tel_no 取会员值，无会员为空串）",
			example = "{\"name\":\"示例店铺\",\"contact\":\"张三\",\"hour\":\"09:00-21:00\",\"is_ziti\":1,"
					+ "\"auto_sync_goods\":0,\"is_delivery\":1,\"is_dada\":0,\"area\":\"北京市 - 北京市\","
					+ "\"split_ledger_info\":null,\"email\":\"a@b.com\",\"tel_no\":\"13800138000\"}")
	public Object basicInfo;
}