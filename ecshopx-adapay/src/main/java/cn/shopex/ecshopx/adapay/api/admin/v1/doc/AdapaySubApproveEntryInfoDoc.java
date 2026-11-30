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
 * 仅 OpenAPI 文档；子商户审批详情 entry_info：member 25 键 + settle 5 条件键 +
 * corp 形态覆盖（corpMap putAll 覆盖同名键，含 id/audit_state 等；另加 area，operator_id 恢复 member 值）。
 * 证据：{@code AdapaySubMerchantSubApproveInfoService.subApproveInfo}。
 */
@Schema(
		name = "AdapaySubApproveEntryInfo",
		description =
			"开户详情（member 25 键；有结算账户加 bank_* 5 键；corp 形态被 corp 34 键覆盖同名并加 area，"
					+ "operator_id 保持 member 值；DataPass 屏蔽态按 person/corp 分别脱敏）")
public class AdapaySubApproveEntryInfoDoc {

	@Schema(description = "会员主键（corp 形态被 corp.id 覆盖）", example = "1")
	public Long id;

	@Schema(description = "AdaPay 应用 id", example = "app-x")
	public String app_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "操作者 id（member 值；corp 覆盖后恢复）", example = "1")
	public Long operator_id;

	@Schema(description = "操作者类型", example = "distributor")
	public String operator_type;

	@Schema(description = "会员类型 person / corp", example = "person")
	public String member_type;

	@Schema(description = "邮箱", example = "a@b.com")
	public String email;

	@Schema(description = "手机号（屏蔽态脱敏）", example = "13800138000")
	public String tel_no;

	@Schema(description = "姓名（person 屏蔽态脱敏）", example = "李四")
	public String user_name;

	@Schema(description = "证件号（person 屏蔽态脱敏）", example = "110101199001011234")
	public String cert_id;

	@Schema(description = "审核状态（corp 形态被 corp.audit_state 覆盖）", example = "E")
	public String audit_state;

	@Schema(description = "审核描述", example = "")
	public String audit_desc;

	@Schema(description = "性别", example = "")
	public String gender;

	@Schema(description = "昵称", example = "")
	public String nickname;

	@Schema(description = "所在地", example = "")
	public String location;

	@Schema(description = "是否可进入结算中心", example = "true")
	public Boolean valid;

	@Schema(description = "是否已开户", example = "true")
	public Boolean is_created;

	@Schema(description = "是否有更新提交", example = "0")
	public Integer is_update;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "交易状态", example = "")
	public String status;

	@Schema(description = "错误描述", example = "")
	public String error_info;

	@Schema(description = "是否短信提醒", example = "1")
	public String is_sms;

	@Schema(description = "证件类型", example = "00")
	public String cert_type;

	@Schema(description = "父 id", example = "0")
	public Long pid;

	// ── settle 5 条件键 ──

	@Schema(description = "结算银行卡号（条件键：有结算账户；person 屏蔽态脱敏）", example = "622200")
	public String bank_card_id;

	@Schema(description = "结算银行卡户名（条件键；person 屏蔽态脱敏）", example = "李四")
	public String bank_card_name;

	@Schema(description = "结算证件号（条件键；person 屏蔽态脱敏）", example = "110101199001011234")
	public String bank_cert_id;

	@Schema(description = "结算预留手机号（条件键；person 屏蔽态脱敏）", example = "13800138000")
	public String bank_tel_no;

	@Schema(description = "结算银行名称（条件键）", example = "中国工商银行")
	public String bank_name;

	// ── corp 覆盖键（member_type=corp 且有 corp 记录）──

	@Schema(description = "请求订单号（corp）", example = "20231127120000123456")
	public String order_no;

	@Schema(description = "开户会员主键（corp.member_id）", example = "1")
	public Long member_id;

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

	@Schema(description = "法人姓名（corp；屏蔽态脱敏）", example = "李四")
	public String legal_person;

	@Schema(description = "法人身份证号（corp；屏蔽态脱敏）", example = "110101199001011234")
	public String legal_cert_id;

	@Schema(description = "法人身份证有效期（corp）", example = "20991231")
	public String legal_cert_id_expires;

	@Schema(description = "法人手机号（corp）", example = "13800138000")
	public String legal_mp;

	@Schema(description = "企业地址（corp；覆盖 member 无此键）", example = "北京市东城区示例路1号")
	public String address;

	@Schema(description = "邮编（corp）", example = "100000")
	public String zip_code;

	@Schema(description = "企业电话（corp，拼写 telphone）", example = "010-12345678")
	public String telphone;

	@Schema(description = "附件路径（corp，原样非 URL）", example = "adapay/1/1700000000/attach.zip")
	public String attach_file;

	@Schema(description = "附件文件名（corp）", example = "attach.zip")
	public String attach_file_name;

	@Schema(description = "确认函附件路径（corp）", example = "")
	public String confirm_letter_file;

	@Schema(description = "确认函附件文件名（corp）", example = "")
	public String confirm_letter_file_name;

	@Schema(description = "银行代码（corp）", example = "01020000")
	public String bank_code;

	@Schema(description = "银行账户类型 1 对公 / 2 对私（corp）", example = "1")
	public String bank_acct_type;

	@Schema(description = "银行卡号（corp；屏蔽态脱敏）", example = "622200")
	public String card_no;

	@Schema(description = "银行卡户名（corp）", example = "示例科技有限公司")
	public String card_name;

	@Schema(description = "地区展示名「省名-市名」（corp；编号查无报「地区编号不存在」）", example = "北京市-北京市")
	public String area;
}