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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取企业用户对象 data，对应 {@code UserEntGetService.get}：
 * 按最新 entry_apply.user_type 取 ent（userEntToSnakeMap 28 键）或 indv（userIndvToSnakeMap 17 键）基底，
 * 叠加派生 user_type/approved_time/ent_type(字符串化)/disabled_type，再把结算卡 Map（25 键去 id=24）putAll 覆盖合并。
 * 键数：ent 无卡 31 / 有卡 45；indv 无卡 21 / 有卡 31。本 schema 为两变体并集 47 键，逐键标注变体与覆盖来源。
 */
@Schema(
		name = "BsPayUserEntInfoData",
		description =
				"进件信息（ent/indv 两变体并集 47 键；ent 无卡 31/有卡 45，indv 无卡 21/有卡 31；"
						+ "结算卡命中时覆盖同名键：req_seq_id/sys_id/huifu_id/company_id/user_type/audit_state/"
						+ "audit_desc/error_info/created/updated，indv 另覆盖 cert_* 4 键）")
public class BsPayUserEntInfoDataDoc {

	@Schema(description = "进件记录 id（bspay_user_ent/bspay_user_indv 主键；结算卡 id 被移除不出现在 data）", example = "1")
	public Long id;

	@Schema(description = "请求流水号（null → \"\"；结算卡命中时被卡值覆盖）", example = "")
	public String req_seq_id;

	@Schema(description = "商户 huifu_id（null → \"\"；结算卡命中时被卡值覆盖）", example = "6666000123456789")
	public String sys_id;

	@Schema(description = "汇付用户 ID（null → \"\"；结算卡命中时被卡值覆盖）", example = "")
	public String huifu_id;

	@Schema(description = "公司 id（nullable；结算卡命中时被卡值覆盖）", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "是否审核成功后修改：1 是 / 0 否", example = "0")
	public Integer is_update;

	// ── ent 变体专有（16 键）──

	@Schema(description = "企业名称（仅 ent；null → \"\"）", example = "示例科技有限公司")
	public String reg_name;

	@Schema(description = "统一社会信用代码（仅 ent）", example = "91310000MA1FL0000X")
	public String license_code;

	@Schema(description = "营业执照有效期类型：0 非长期 / 1 长期（仅 ent）", example = "0")
	public Integer license_validity_type;

	@Schema(description = "成立日期 yyyyMMdd（仅 ent）", example = "20200101")
	public String license_begin_date;

	@Schema(description = "营业期限结束日期 yyyyMMdd（仅 ent；长期有效为空串）", example = "20400101")
	public String license_end_date;

	@Schema(description = "住所省 id（仅 ent；创建时 license_regions_id 第 1 段）", example = "310000")
	public String reg_prov_id;

	@Schema(description = "住所市 id（仅 ent）", example = "310100")
	public String reg_area_id;

	@Schema(description = "住所区 id（仅 ent）", example = "310101")
	public String reg_district_id;

	@Schema(description = "住所详细地址（仅 ent）", example = "示例路100号")
	public String reg_detail;

	@Schema(description = "法人姓名（仅 ent）", example = "张三")
	public String legal_name;

	@Schema(description = "法人身份证号码（仅 ent）", example = "310101199001011234")
	public String legal_cert_no;

	@Schema(description = "法人身份证有效期类型：0 非长期 / 1 长期（仅 ent）", example = "0")
	public Integer legal_cert_validity_type;

	@Schema(description = "法人身份证有效期开始 yyyyMMdd（仅 ent）", example = "20150101")
	public String legal_cert_begin_date;

	@Schema(description = "法人身份证有效期截止 yyyyMMdd（仅 ent）", example = "20350101")
	public String legal_cert_end_date;

	@Schema(description = "联系人姓名（仅 ent；创建时强制等于 legal_name）", example = "张三")
	public String contact_name;

	@Schema(description = "联系人手机（仅 ent）", example = "13800138000")
	public String contact_mobile;

	// ── indv 变体专有（2 键）──

	@Schema(description = "个人姓名（仅 indv）", example = "李四")
	public String name;

	@Schema(description = "个人手机号（仅 indv）", example = "13800138000")
	public String mobile_no;

	// ── 证件 4 键：indv 基底自带；ent 变体仅结算卡命中时出现；均会被卡值覆盖 ──

	@Schema(description = "持卡人身份证号（indv 基底 / 结算卡覆盖；ent 无卡时无此键）", example = "310101199001011234")
	public String cert_no;

	@Schema(description = "持卡人身份证有效期类型：0 非长期 / 1 长期（indv 基底 / 结算卡覆盖）", example = "0")
	public Integer cert_validity_type;

	@Schema(description = "持卡人证件有效期开始 yyyyMMdd（indv 基底 / 结算卡覆盖）", example = "20150101")
	public String cert_begin_date;

	@Schema(description = "持卡人证件有效期截止 yyyyMMdd（indv 基底 / 结算卡覆盖）", example = "20350101")
	public String cert_end_date;

	// ── 审核与时间（基底键，结算卡命中时被卡值覆盖）──

	@Schema(
			description =
					"审核状态（结算卡命中时为卡状态 A 审核中/B 配置成功/C 配置失败；无卡时为进件状态"
							+ " A 待审核/B 审核失败/C 开户失败/D 开户成功未建结算账户/E 开户与结算账户成功）",
			example = "E")
	public String audit_state;

	@Schema(description = "审核结果描述（结算卡命中时被卡值覆盖）", example = "")
	public String audit_desc;

	@Schema(description = "错误描述（结算卡命中时被卡值覆盖）", example = "")
	public String error_info;

	@Schema(description = "创建时间 Unix 秒（结算卡命中时被卡值覆盖）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间 Unix 秒（nullable；结算卡命中时被卡值覆盖）", nullable = true, example = "1700000000")
	public Integer updated;

	// ── 派生键 ──

	@Schema(
			description = "进件类型 ent/indv（取 entry_apply.user_type 原值；结算卡命中时被卡 user_type 覆盖，通常同值）",
			example = "ent")
	public String user_type;

	@Schema(
			description = "申请单更新时间（entry_apply.updated 的 Unix 秒字符串；null → null；并非审核通过时间专字段）",
			nullable = true,
			example = "1700000000")
	public String approved_time;

	@Schema(
			description =
					"公司类型字符串（ent：1 政府机构 2 国营企业 3 私营企业 4 外资企业 5 个体工商户 6 其它组织"
							+ " 7 事业单位 8 集体经济；indv 恒 \"\"；null → \"\"）",
			example = "3")
	public String ent_type;

	@Schema(
			description =
					"禁用范围派生：合并后 audit_state=D → user，E → all，其余 \"\"；"
							+ "结算卡命中时基于卡 audit_state（A/B/C）恒 \"\"",
			example = "all")
	public String disabled_type;

	// ── 结算卡专有（仅卡命中时出现，10 键）──

	@Schema(description = "进件 id（结算卡 user_id；仅卡命中）", example = "1")
	public Long user_id;

	@Schema(description = "结算银行账户类型字符串：0 对公 / 1 对私 / 2 对私非法人（仅卡命中）", example = "0")
	public String card_type;

	@Schema(description = "结算卡持卡人姓名（仅卡命中；ent 创建时恒取 legal_name）", example = "张三")
	public String card_name;

	@Schema(description = "结算银行卡号（仅卡命中）", example = "6222020200112233445")
	public String card_no;

	@Schema(description = "开户行省 id（仅卡命中；创建时 card_regions_id 第 1 段）", example = "310000")
	public String prov_id;

	@Schema(description = "开户行市 id（仅卡命中）", example = "310100")
	public String area_id;

	@Schema(description = "结算卡银行号（仅卡命中；对公必填）", example = "01020000")
	public String bank_code;

	@Schema(description = "结算卡支行名称（仅卡命中；对公必填）", example = "示例银行上海分行")
	public String branch_name;

	@Schema(description = "结算卡绑定手机号（仅卡命中）", example = "13900139000")
	public String mp;

	@Schema(description = "结算卡申请单号（仅卡命中）", example = "")
	public String apply_no;
}