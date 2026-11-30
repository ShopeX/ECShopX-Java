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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺详情 adapayMemberInfo 段（AdapayDistributorMemberInfoService.buildMemberInfoSection）。
 * 多分支联合（字段随分支出现，均可选）：
 * 无会员 → 仅 basicInfo（店铺基础信息）；个人会员 → memberToSnakeMap 25 键 + 结算账户 6 键 + audit_desc_1/2；
 * 企业会员（member_type=corp）→ 追加 corpToSnakeMap 企业键。datapass_block=1 时 user_name/tel_no/cert_id/bank_* /legal_* 等脱敏。
 * 类型证据：AdapayMember / AdapayCorpMember 域 + buildWithMember/loadBasicInfoForDistributor。
 */
@Schema(name = "DistributionDistributorInfoAdapayMember", description = "Adapay 会员信息段（多分支联合，字段随分支出现）")
public class DistributionDistributorInfoAdapayMemberDoc {

	@Schema(description = "会员 ID", nullable = true, example = "1")
	public Long id;

	@Schema(description = "应用 app_id", nullable = true, example = "app_001")
	public String app_id;

	@Schema(description = "用户地址", nullable = true)
	public String location;

	@Schema(description = "公司 ID", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "父 ID", nullable = true, example = "0")
	public Long pid;

	@Schema(description = "是否审核成功后修改（1 是 / 0 否）", nullable = true, example = "0")
	public Integer is_update;

	@Schema(description = "操作者 ID", nullable = true, example = "1")
	public Integer operator_id;

	@Schema(description = "操作者类型（distributor/dealer/promoter）", nullable = true, example = "distributor")
	public String operator_type;

	@Schema(description = "用户邮箱", nullable = true)
	public String email;

	@Schema(description = "账户类型（person 个人 / corp 企业）", nullable = true, example = "person")
	public String member_type;

	@Schema(description = "性别（MALE/FEMALE）", nullable = true)
	public String gender;

	@Schema(description = "用户昵称", nullable = true)
	public String nickname;

	@Schema(description = "用户手机号（datapass 脱敏）", nullable = true, example = "13800000000")
	public String tel_no;

	@Schema(description = "用户姓名（datapass 脱敏）", nullable = true, example = "张三")
	public String user_name;

	@Schema(description = "证件类型（00 身份证）", nullable = true, example = "00")
	public String cert_type;

	@Schema(description = "证件号（datapass 脱敏）", nullable = true)
	public String cert_id;

	@Schema(description = "是否短信提醒（1 是 / 0 否）", nullable = true)
	public String is_sms;

	@Schema(description = "审核状态（A 待审核 / B 审核失败 / C 开户失败 / D 开户成功未建结算账户 / E 成功）", nullable = true, example = "E")
	public String audit_state;

	@Schema(description = "审核结果描述", nullable = true)
	public String audit_desc;

	@Schema(description = "当前交易状态（pending/succeeded/failed）", nullable = true)
	public String status;

	@Schema(description = "错误描述", nullable = true)
	public String error_info;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "是否点过结算中心", nullable = true, example = "false")
	public Boolean valid;

	@Schema(description = "会员是否创建成功", nullable = true, example = "true")
	public Boolean is_created;

	@Schema(description = "结算账户 ID（结算账户存在时）", nullable = true)
	public String settle_account_id;

	@Schema(description = "银行卡 ID（datapass 脱敏）", nullable = true)
	public String bank_card_id;

	@Schema(description = "银行卡户名（datapass 脱敏）", nullable = true)
	public String bank_card_name;

	@Schema(description = "银行证件号（datapass 脱敏）", nullable = true)
	public String bank_cert_id;

	@Schema(description = "银行手机号（datapass 脱敏）", nullable = true)
	public String bank_tel_no;

	@Schema(description = "银行名称", nullable = true)
	public String bank_name;

	@Schema(description = "审核描述拆分 1（audit_desc 按 ### 拆分）", nullable = true)
	public String audit_desc_1;

	@Schema(description = "审核描述拆分 2", nullable = true)
	public String audit_desc_2;

	@Schema(description = "请求订单号（企业分支）", nullable = true)
	public String order_no;

	@Schema(description = "member_id（企业分支）", nullable = true)
	public Long member_id;

	@Schema(description = "经销商 ID（企业分支）", nullable = true)
	public Long dealer_id;

	@Schema(description = "店铺 ID（企业分支）", nullable = true)
	public Long distributor_id;

	@Schema(description = "企业名称（企业分支）", nullable = true)
	public String name;

	@Schema(description = "省份编码（企业分支）", nullable = true)
	public String prov_code;

	@Schema(description = "地区编码（企业分支）", nullable = true)
	public String area_code;

	@Schema(description = "统一社会信用码（企业分支）", nullable = true)
	public String social_credit_code;

	@Schema(description = "统一社会信用证有效期（企业分支）", nullable = true)
	public String social_credit_code_expires;

	@Schema(description = "经营范围（企业分支）", nullable = true)
	public String business_scope;

	@Schema(description = "法人姓名（企业分支，datapass 脱敏）", nullable = true)
	public String legal_person;

	@Schema(description = "法人身份证号（企业分支，datapass 脱敏）", nullable = true)
	public String legal_cert_id;

	@Schema(description = "法人身份证有效期（企业分支）", nullable = true)
	public String legal_cert_id_expires;

	@Schema(description = "法人手机号（企业分支，datapass 脱敏）", nullable = true)
	public String legal_mp;

	@Schema(description = "企业地址（企业分支）", nullable = true)
	public String address;

	@Schema(description = "邮编（企业分支）", nullable = true)
	public String zip_code;

	@Schema(description = "企业电话（企业分支）", nullable = true)
	public String telphone;

	@Schema(description = "上传附件（企业分支）", nullable = true)
	public String attach_file;

	@Schema(description = "附件文件名（企业分支）", nullable = true)
	public String attach_file_name;

	@Schema(description = "经销商确认函附件（企业分支）", nullable = true)
	public String confirm_letter_file;

	@Schema(description = "经销商确认函附件文件名（企业分支）", nullable = true)
	public String confirm_letter_file_name;

	@Schema(description = "银行代码（企业分支）", nullable = true)
	public String bank_code;

	@Schema(description = "银行账户类型（1 对公 / 2 对私，企业分支）", nullable = true)
	public String bank_acct_type;

	@Schema(description = "银行卡号（企业分支，datapass 脱敏）", nullable = true)
	public String card_no;

	@Schema(description = "银行卡户名（企业分支）", nullable = true)
	public String card_name;

	@Schema(description = "店铺基础信息（无会员分支；name/contact/hour/is_ziti/auto_sync_goods/is_delivery/is_dada/area/split_ledger_info）", nullable = true)
	public Object basicInfo;
}