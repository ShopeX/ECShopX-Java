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
 * 仅 OpenAPI 文档；更新个人用户对象请求体（{@code @FlexibleBody Map}，必填）。
 * 证据：{@code UserIndvController.update} → {@code UserIndvUpdateService.update}。
 * **校验复用企业更新 validateEntUpdateBody（25 键，企业字段也必填）**+ checkIndvCertAndRegions
 * （cert_no 正则 + card_regions_id 仅 2 元素数组）。
 * 发送汇付 V2UserBasicdataIndv 的 6 个资料字段**全部取库中现值**（入参仅校验并记入 user_update_log.data 快照，
 * 不发送、不落业务表）；DB 仅置 is_update=1 + 新 req_seq_id + updated。company_id 被 JWT 覆盖忽略。
 */
@Schema(
		name = "BsPayUserIndvUpdateBody",
		description =
				"更新个人用户请求体（25 个被读取键：20 无条件必填 + 5 条件必填；校验复用企业更新规则，"
						+ "企业字段也必填；全部入参仅校验/记日志，汇付资料取库中现值）")
public class BsPayUserIndvUpdateBodyDoc {

	@Schema(
			description =
					"个人进件 id（Number 或数字字符串，须 >0；缺失/空白/非数字/≤0 均报「Id必填」；"
							+ "按 id+company_id 查 bspay_user_indv，查无报「开户信息不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "3")
	public Object id;

	@Schema(
			description = "企业名称（校验复用企业更新规则：trim 后非空，否则「企业名称必填」；本接口仅校验/记日志，不发送汇付）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String reg_name;

	@Schema(
			description = "营业执照号（trim 后非空，否则「营业执照号必填」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "91310000MA1FL0000X")
	public String license_code;

	@Schema(
			description =
					"营业执照有效期类型（整数或数字字符串；仅校验可解析整数）；缺失「营业执照有效期类型必填」，"
							+ "非整数「营业执照有效期类型格式错误」；=0 时 license_end_date 必填；仅校验/记日志",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object license_validity_type;

	@Schema(
			description = "营业执照有效期起始日期（yyyyMMdd；空报「营业执照有效期起始日期必填」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20200101")
	public String license_begin_date;

	@Schema(
			description = "营业执照有效期结束日期（yyyyMMdd；license_validity_type=0 时必填，空报「营业执照有效期结束日期必填」；仅校验/记日志）",
			example = "20400101")
	public String license_end_date;

	@Schema(
			description =
					"注册地区省市区 id（3 段：省/市/区；数组或逗号分隔字符串；缺失/空报「注册地区必填」，"
							+ "非 3 段或含空段报「住所省市区数据格式错误」；拆为 reg_prov_id 等仅入日志快照）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\",\"310101\"]")
	public List<String> license_regions_id;

	@Schema(
			description = "注册地址详细地址（空报「注册地址必填」；超 60 码点截断；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例路100号")
	public String reg_detail;

	@Schema(
			description = "法人姓名（空报「法人姓名必填」；超 20 码点截断；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "张三")
	public String legal_name;

	@Schema(
			description =
					"法人身份证号码（trim；18 位否则「法人身份证号码必须是18位」；须匹配身份证正则否则「法人身份证号码格式错误」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "310101199001011234")
	public String legal_cert_no;

	@Schema(
			description =
					"法人身份证有效期类型（整数或数字字符串；仅校验可解析整数）；缺失「法人身份证有效期类型必填」，"
							+ "非整数「法人身份证有效期类型格式错误」；=0 时 legal_cert_end_date 必填；仅校验/记日志",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object legal_cert_validity_type;

	@Schema(
			description = "法人身份证有效期起始日期（yyyyMMdd；空报「法人身份证有效期起始日期必填」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20150101")
	public String legal_cert_begin_date;

	@Schema(
			description = "法人身份证有效期截止日期（yyyyMMdd；legal_cert_validity_type=0 时必填，空报「法人身份证有效期截止日期必填」；仅校验/记日志）",
			example = "20350101")
	public String legal_cert_end_date;

	@Schema(
			description = "联系人手机（trim 后长度必须 11 位否则「联系人手机必须是11位」；仅校验/记日志；汇付 mobile_no 取库中现值）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String contact_mobile;

	@Schema(
			description = "公司类型（仅校验 trim 后非空，否则「公司类型必填」；仅记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "3")
	public Object ent_type;

	@Schema(
			description =
					"结算银行账户类型（整数或数字字符串；允许 0 对公 / 1 对私 / 2 对私非法人，其他值报「银行卡类型错误」）；"
							+ "=0 时 bank_code 必填，=1 时 cert_no 必填；派生持卡人覆盖 card_name 入参；仅校验/记日志",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object card_type;

	@Schema(
			description =
					"持卡人姓名（trim 后非空否则「持卡人姓名必填」，超 20 码点报「持卡人姓名不能超过20个字符」；"
							+ "校验后被派生值覆盖：card_type=1→legal_name，否则 reg_name；仅入日志快照）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "王五")
	public String card_name;

	@Schema(
			description = "结算银行卡号（trim 后非空，否则「银行卡号必填」；仅校验/记日志，不更新结算卡）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6217000010012345678")
	public String card_no;

	@Schema(
			description =
					"银行卡开户地区省市 id（**仅接受 2 元素数组**：省/市，逗号字符串不支持；缺失报「银行卡开户地区必填」，"
							+ "非数组/非 2 元素/含空段报「开户行所在省市格式错误」；拆为 prov_id/area_id 仅入日志快照）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\"]")
	public List<String> card_regions_id;

	@Schema(
			description = "结算卡银行号（card_type=0 对公时必填，空报「银行号必填」；仅校验/记日志）",
			example = "01020000")
	public String bank_code;

	@Schema(
			description =
					"个人身份证号（card_type=1 时必填，空报「持卡人身份证号必填」；非空时须匹配 18 位身份证正则"
							+ "否则「身份证号码格式错误」；仅校验/记日志，汇付 cert_no 取库中现值）",
			example = "310101199203034567")
	public String cert_no;

	@Schema(
			description =
					"持卡人身份证有效期类型（整数或数字字符串；仅校验可解析整数）；缺失「持卡人身份证有效期类型必填」，"
							+ "非整数「持卡人身份证有效期类型格式错误」；=0 时 cert_end_date 必填；仅校验/记日志",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object cert_validity_type;

	@Schema(
			description = "持卡人身份证有效期起始日期（yyyyMMdd；空报「持卡人身份证有效期起始日期必填」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20180101")
	public String cert_begin_date;

	@Schema(
			description = "持卡人身份证有效期截止日期（yyyyMMdd；cert_validity_type=0 时必填，空报「持卡人身份证有效期截止日期必填」；仅校验/记日志）",
			example = "20380101")
	public String cert_end_date;

	@Schema(
			description = "银行预留手机号（trim 后长度必须 11 位否则「银行卡绑定手机号必须是11位」；仅校验/记日志）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13700137000")
	public String mp;
}