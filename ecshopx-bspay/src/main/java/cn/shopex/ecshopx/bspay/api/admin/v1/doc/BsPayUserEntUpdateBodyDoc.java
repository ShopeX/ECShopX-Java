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
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新企业用户对象（已开户走汇付修改）请求体（{@code @FlexibleBody Map}，必填）。
 * 证据：{@code UserEntController.update} → {@code UserEntUpdateService.update}
 * （validateEntUpdateBody 25 键校验 → normalizeEntBodyParamsForUpdate → 汇付 V2UserBasicdataEntModify）。
 * 校验文案与 create/modify 不同（营业执照号必填/注册地区必填等）；card_type 允许 0/1/2；
 * card_name 必填且 ≤20 码点但随后被派生覆盖；cert_*（持卡人证件）与 ent_type、卡字段仅校验并记入
 * user_update_log.data 快照，不发送汇付、不落业务表。company_id 被 JWT 覆盖忽略。
 */
@Schema(
		name = "BsPayUserEntUpdateBody",
		description =
				"更新企业用户请求体（25 个被读取键：20 无条件必填 + 5 条件必填；"
						+ "仅企业基本资料 14 字段发送汇付修改，其余键仅校验/记日志；company_id/contact_name 入参被忽略）")
public class BsPayUserEntUpdateBodyDoc {

	@Schema(
			description =
					"企业进件 id（Number 或数字字符串，须 >0；缺失/空白/非数字/≤0 均报「Id必填」；"
							+ "按 id+company_id 查 bspay_user_ent，查无报「开户信息不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description = "企业名称（trim 后非空，否则「企业名称必填」；发送汇付 reg_name）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String reg_name;

	@Schema(
			description = "营业执照号（trim 后非空，否则「营业执照号必填」；不校验格式；发送汇付 license_code）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "91310000MA1FL0000X")
	public String license_code;

	@Schema(
			description =
					"营业执照有效期类型：0 非长期有效 / 1 长期有效（整数或数字字符串；仅校验可解析整数）；"
							+ "缺失「营业执照有效期类型必填」，非整数「营业执照有效期类型格式错误」；=0 时 license_end_date 必填",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object license_validity_type;

	@Schema(
			description = "营业执照有效期起始日期（yyyyMMdd；空报「营业执照有效期起始日期必填」；发送汇付）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20200101")
	public String license_begin_date;

	@Schema(
			description = "营业执照有效期结束日期（yyyyMMdd；license_validity_type=0 时必填，空报「营业执照有效期结束日期必填」；发送汇付）",
			example = "20400101")
	public String license_end_date;

	@Schema(
			description =
					"注册地区省市区 id（3 段：省/市/区；数组或逗号分隔字符串；缺失/空报「注册地区必填」，"
							+ "非 3 段或含空段报「住所省市区数据格式错误」；拆为 reg_prov_id/reg_area_id/reg_district_id 发送汇付）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\",\"310101\"]")
	public List<String> license_regions_id;

	@Schema(
			description = "注册地址详细地址（空报「注册地址必填」；超 60 码点截断；发送汇付 reg_detail）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例路100号")
	public String reg_detail;

	@Schema(
			description =
					"法人姓名（空报「法人姓名必填」；超 20 码点截断；发送汇付 legal_name，同时覆盖 contact_name）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "张三")
	public String legal_name;

	@Schema(
			description =
					"法人身份证号码（trim；18 位否则「法人身份证号码必须是18位」；须匹配身份证正则否则「法人身份证号码格式错误」；"
							+ "发送汇付 legal_cert_no，legal_cert_type 固定 00）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "310101199001011234")
	public String legal_cert_no;

	@Schema(
			description =
					"法人身份证有效期类型：0 非长期有效 / 1 长期有效（整数或数字字符串；仅校验可解析整数）；"
							+ "缺失「法人身份证有效期类型必填」，非整数「法人身份证有效期类型格式错误」；=0 时 legal_cert_end_date 必填",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object legal_cert_validity_type;

	@Schema(
			description = "法人身份证有效期起始日期（yyyyMMdd；空报「法人身份证有效期起始日期必填」；发送汇付）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20150101")
	public String legal_cert_begin_date;

	@Schema(
			description =
					"法人身份证有效期截止日期（yyyyMMdd；legal_cert_validity_type=0 时必填，空报「法人身份证有效期截止日期必填」；"
							+ "仅校验/记日志，不发送汇付）",
			example = "20350101")
	public String legal_cert_end_date;

	@Schema(
			description = "联系人手机（trim 后长度必须 11 位否则「联系人手机必须是11位」；不校验数字；发送汇付 contact_mobile）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String contact_mobile;

	@Schema(
			description =
					"公司类型（仅校验 trim 后非空，否则「公司类型必填」；本接口不解析整数、不发送汇付、仅记日志；"
							+ "语义 1 政府机构 2 国营企业 3 私营企业 4 外资企业 5 个体工商户 6 其它组织 7 事业单位 8 集体经济）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "3")
	public Object ent_type;

	@Schema(
			description =
					"结算银行账户类型（整数或数字字符串；本接口允许 0 对公 / 1 对私 / 2 对私非法人，"
							+ "其他值报「银行卡类型错误」）；=0 时 bank_code 必填，=1 时 cert_no 必填；"
							+ "派生持卡人（=1→legal_name，否则 reg_name）覆盖 card_name 入参；仅校验/记日志，不发送汇付",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object card_type;

	@Schema(
			description =
					"持卡人姓名（trim 后非空否则「持卡人姓名必填」，超 20 码点报「持卡人姓名不能超过20个字符」；"
							+ "校验后被派生值覆盖：card_type=1→legal_name，否则 reg_name；仅入日志快照）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "张三")
	public String card_name;

	@Schema(
			description = "结算银行卡号（trim 后非空，否则「银行卡号必填」；不校验格式；仅校验/记日志，不发送汇付、不更新结算卡）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6222020200112233445")
	public String card_no;

	@Schema(
			description =
					"银行卡开户地区省市 id（2 段：省/市；数组或逗号分隔字符串；缺失/空报「银行卡开户地区必填」，"
							+ "非 2 段或含空段报「银行卡开户地区数据格式错误」；拆为 prov_id/area_id 仅入日志快照）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\"]")
	public List<String> card_regions_id;

	@Schema(
			description = "结算卡银行号（card_type=0 对公时必填，空报「银行号必填」；仅校验/记日志，不发送汇付）",
			example = "01020000")
	public String bank_code;

	@Schema(
			description = "持卡人身份证号（card_type=1 对私时必填，空报「持卡人身份证号必填」；仅校验/记日志，不发送汇付）",
			example = "310101199001011234")
	public String cert_no;

	@Schema(
			description =
					"持卡人身份证有效期类型：0 非长期有效 / 1 长期有效（整数或数字字符串；仅校验可解析整数）；"
							+ "缺失「持卡人身份证有效期类型必填」，非整数「持卡人身份证有效期类型格式错误」；"
							+ "=0 时 cert_end_date 必填；仅校验/记日志",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object cert_validity_type;

	@Schema(
			description = "持卡人身份证有效期起始日期（yyyyMMdd；空报「持卡人身份证有效期起始日期必填」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20150101")
	public String cert_begin_date;

	@Schema(
			description =
					"持卡人身份证有效期截止日期（yyyyMMdd；cert_validity_type=0 时必填，空报「持卡人身份证有效期截止日期必填」；仅校验/记日志）",
			example = "20350101")
	public String cert_end_date;

	@Schema(
			description = "结算银行卡绑定手机号（trim 后长度必须 11 位否则「银行卡绑定手机号必须是11位」；仅校验/记日志，不发送汇付）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13900139000")
	public String mp;
}