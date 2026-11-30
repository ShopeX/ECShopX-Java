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
 * 仅 OpenAPI 文档；开户详情 entry_info（ent/indv 双形态合并视图）：
 * ent = entToSnakeMap 28 键 + ent_type_value/reg_area；indv = indvToSnakeMap 17 键；
 * 共同追加 user_type/approved_time/member_type/tel_no 与形态派生别名；
 * 结算卡 8 键为条件键（有卡才出现），indv 另有 4 个 bank_* 别名条件键。
 */
@Schema(name = "BsPaySubApproveEntryInfo", description = "开户详情（ent 上限 55 键 / indv 上限 39 键，含条件结算卡键）")
public class BsPaySubApproveEntryInfoDoc {

	@Schema(description = "KYC 主体 id", nullable = true, example = "1")
	public Long id;

	@Schema(description = "请求流水号")
	public String req_seq_id;

	@Schema(description = "系统号")
	public String sys_id;

	@Schema(description = "汇付 id")
	public String huifu_id;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "是否更新进件", nullable = true)
	public Integer is_update;

	@Schema(description = "企业注册名称", example = "示例科技有限公司")
	public String reg_name;

	@Schema(description = "营业执照号")
	public String license_code;

	@Schema(description = "执照有效期类型（0 非长期/1 长期）", nullable = true)
	public Integer license_validity_type;

	@Schema(description = "执照起始日期")
	public String license_begin_date;

	@Schema(description = "执照结束日期")
	public String license_end_date;

	@Schema(description = "注册省编码")
	public String reg_prov_id;

	@Schema(description = "注册市编码")
	public String reg_area_id;

	@Schema(description = "注册区编码")
	public String reg_district_id;

	@Schema(description = "注册详细地址")
	public String reg_detail;

	@Schema(description = "法人姓名（屏蔽态经 legal_person 脱敏，本键原样）")
	public String legal_name;

	@Schema(description = "法人证件号")
	public String legal_cert_no;

	@Schema(description = "法人证件有效期类型", nullable = true)
	public Integer legal_cert_validity_type;

	@Schema(description = "法人证件起始日期")
	public String legal_cert_begin_date;

	@Schema(description = "法人证件结束日期")
	public String legal_cert_end_date;

	@Schema(description = "联系人姓名")
	public String contact_name;

	@Schema(description = "联系人手机号")
	public String contact_mobile;

	@Schema(description = "企业类型 1~8", nullable = true)
	public Integer ent_type;

	@Schema(description = "汇付审核状态")
	public String audit_state;

	@Schema(description = "审核描述")
	public String audit_desc;

	@Schema(description = "错误信息")
	public String error_info;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer updated;

	@Schema(description = "企业类型显示值（1 政府机构/2 国营企业/3 私营企业/4 外资企业/5 个体工商户/6 其它组织/7 事业单位/8 集体经济；未知空串）", example = "私营企业")
	public String ent_type_value;

	@Schema(description = "注册地区（省名-市名-区名，查无空段）", example = "上海市-上海市-嘉定区")
	public String reg_area;

	@Schema(description = "进件主体类型：ent / indv", example = "ent")
	public String user_type;

	@Schema(description = "审批时间（取申请记录 updated）", nullable = true, example = "1700000000")
	public Integer approved_time;

	@Schema(description = "结算卡号（条件键：有结算卡才出现；corp 屏蔽态脱敏）")
	public String card_no;

	@Schema(description = "结算卡户名（条件键）")
	public String card_name;

	@Schema(description = "持卡人证件号（条件键）")
	public String bank_cert_no;

	@Schema(description = "银行预留手机号（条件键）")
	public String mp;

	@Schema(description = "卡类型（条件键）")
	public String card_type;

	@Schema(description = "银行编码（条件键）")
	public String bank_code;

	@Schema(description = "支行名称（条件键）")
	public String branch_name;

	@Schema(description = "开户省市（条件键：省名-市名，查无空段）")
	public String card_area;

	@Schema(description = "结算卡号别名（条件键：仅 indv 且有卡；屏蔽态脱敏）")
	public String bank_card_id;

	@Schema(description = "结算卡户名别名（条件键：仅 indv；屏蔽态脱敏）")
	public String bank_card_name;

	@Schema(description = "持卡人证件号别名（条件键：仅 indv；屏蔽态脱敏）")
	public String bank_cert_id;

	@Schema(description = "银行预留手机号别名（条件键：仅 indv；屏蔽态脱敏）")
	public String bank_tel_no;

	@Schema(description = "会员形态：ent→corp / indv→person", example = "corp")
	public String member_type;

	@Schema(description = "法人姓名（ent 形态；屏蔽态脱敏）")
	public String legal_person;

	@Schema(description = "法人证件号（ent 形态；屏蔽态脱敏）")
	public String legal_cert_id;

	@Schema(description = "个人姓名（indv 形态；屏蔽态脱敏）")
	public String user_name;

	@Schema(description = "个人证件号（indv 形态；屏蔽态脱敏）")
	public String cert_id;

	@Schema(description = "联系手机号（ent=contact_mobile / indv=mobile_no；屏蔽态脱敏）")
	public String tel_no;
}
