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
 * 仅 OpenAPI 文档；修改企业用户对象(未开户)请求体（{@code @FlexibleBody Map}，必填）。
 * 证据：{@code UserEntController.modify} → {@code UserEntModifyService.modify}
 * （validateEntModifyBody=id+create 同款 20 键校验 → normalizeEntBodyParams → 白名单更新）。
 * company_id 被 JWT 覆盖忽略；contact_name 强制写为 legal_name；card_name 派生（card_type=1→legal_name，
 * 否则 reg_name），仅 audit_state 非 D/E 时写卡；reg_prov_id 等直传被 license_regions_id 拆分覆盖。
 * 白名单另含 8 个可选直写键（req_seq_id/sys_id/huifu_id/is_update/audit_state/audit_desc/error_info/created）。
 */
@Schema(
		name = "BsPayUserEntModifyBody",
		description =
				"修改企业用户请求体（29 个被读取键：id + create 同款 20 键 + 8 个白名单可选直写键；"
						+ "company_id/contact_name/card_name 入参被忽略或派生）")
public class BsPayUserEntModifyBodyDoc {

	@Schema(
			description =
					"企业进件 id（Number 或数字字符串，须 >0；缺失/空白/非数字/≤0 均报「Id必填」；"
							+ "按 id+company_id 查 bspay_user_ent，查无报「开户信息不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description = "企业名称（trim 后非空，否则「企业名称必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例科技有限公司")
	public String reg_name;

	@Schema(
			description = "统一社会信用代码（trim 后非空，否则「统一社会信用代码必填」；不校验格式）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "91310000MA1FL0000X")
	public String license_code;

	@Schema(
			description =
					"营业执照有效期类型：0 非长期有效 / 1 长期有效（整数或数字字符串；仅校验可解析整数，不限 0/1）；"
							+ "缺失「营业期限类型必填」，非整数「营业期限类型格式错误」；=0 时 license_end_date 必填",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object license_validity_type;

	@Schema(
			description = "成立日期（yyyyMMdd 字符串；空报「成立日期必填」；不校验日期格式）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20200101")
	public String license_begin_date;

	@Schema(
			description = "营业期限结束日期（yyyyMMdd；license_validity_type=0 时必填，空报「营业期限必填」）",
			example = "20400101")
	public String license_end_date;

	@Schema(
			description =
					"住所省市区 id（3 段：省/市/区；数组或逗号分隔字符串；缺失/空报「住所省市区必填」，"
							+ "非 3 段或含空段报「住所省市区数据格式错误」；拆为 reg_prov_id/reg_area_id/reg_district_id，"
							+ "直传这三个键会被覆盖）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\",\"310101\"]")
	public List<String> license_regions_id;

	@Schema(
			description = "住所详细地址（空报「住所详细地址地址必填」；超 60 码点截断）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例路100号")
	public String reg_detail;

	@Schema(
			description =
					"法人姓名（空报「法人姓名必填」；超 20 码点截断；同时写入 contact_name；"
							+ "card_type=1 时派生为结算卡持卡人）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "张三")
	public String legal_name;

	@Schema(
			description =
					"法人身份证号码（trim；18 位 + 身份证正则，否则「法人身份证号码必须是18位」/「法人身份证号码格式错误」；"
							+ "原 audit_state 为 D/E 时不更新企业表本字段，但结算卡 cert_no 仍被其覆盖）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "310101199001011234")
	public String legal_cert_no;

	@Schema(
			description =
					"法人身份证有效期类型：0 非长期有效 / 1 长期有效（整数或数字字符串；仅校验可解析整数）；"
							+ "缺失「法人身份证有效期类型必填」，非整数「法人身份证有效期类型格式错误」；=0 时 legal_cert_end_date 必填；"
							+ "同时写结算卡 cert_validity_type",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object legal_cert_validity_type;

	@Schema(
			description = "法人身份证有效期开始日期（yyyyMMdd；空报「法人身份证开始有效期必填」；同时写结算卡 cert_begin_date）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20150101")
	public String legal_cert_begin_date;

	@Schema(
			description =
					"法人身份证有效期截止日期（yyyyMMdd；legal_cert_validity_type=0 时必填，空报「法人身份证结束有效期必填」；"
							+ "同时写结算卡 cert_end_date）",
			example = "20350101")
	public String legal_cert_end_date;

	@Schema(
			description = "联系人手机（trim 后长度必须 11 位否则「手机必须是11位」；不校验数字）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String contact_mobile;

	@Schema(
			description =
					"公司类型（整数或数字字符串；1 政府机构 2 国营企业 3 私营企业 4 外资企业 5 个体工商户 6 其它组织"
							+ " 7 事业单位 8 集体经济；仅校验可解析整数，不限范围）；缺失「企业类型必填」，非整数「企业类型格式错误」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "3")
	public Object ent_type;

	@Schema(
			description = "结算银行卡号（trim 后非空，否则「银行卡号必填」；不校验格式；写结算卡 card_no）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6222020200112233445")
	public String card_no;

	@Schema(
			description =
					"开户行所在省市 id（2 段：省/市；数组或逗号分隔字符串；缺失/空报「开户行所在省市必填」，"
							+ "非 2 段或含空段报「银行卡开户地区数据格式错误」；拆为 prov_id/area_id 写结算卡）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\"]")
	public List<String> card_regions_id;

	@Schema(
			description =
					"结算银行账户类型（整数或数字字符串；本接口仅 0 对公 / 1 对私，其他值报「结算银行账户类型错误」）；"
							+ "=0 时 bank_code/branch_name 必填；=1 时卡持卡人派生为 legal_name，否则 reg_name"
							+ "（原 audit_state 为 D/E 时不更新卡持卡人）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object card_type;

	@Schema(description = "结算卡银行号（card_type=0 对公时必填，空报「银行号必填」）", example = "01020000")
	public String bank_code;

	@Schema(description = "结算卡支行名称（card_type=0 对公时必填，空报「支行名称必填」）", example = "示例银行上海分行")
	public String branch_name;

	@Schema(
			description = "结算银行卡绑定手机号（trim 后长度必须 11 位否则「银行卡绑定手机号必须是11位」；不校验数字）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13900139000")
	public String mp;

	// ── 白名单可选直写键（containsKey 才更新企业表对应列）──

	@Schema(description = "请求流水号（可选白名单直写：键出现即 trim 后写 bspay_user_ent.req_seq_id）", example = "")
	public String req_seq_id;

	@Schema(description = "商户 huifu_id（可选白名单直写：键出现即 trim 后写 bspay_user_ent.sys_id）", example = "6666000123456789")
	public String sys_id;

	@Schema(description = "汇付用户 ID（可选白名单直写：键出现即 trim 后写 bspay_user_ent.huifu_id）", example = "")
	public String huifu_id;

	@Schema(
			description =
					"是否审核成功后修改标记（可选白名单直写：Number 或数字字符串转 int，不限 0/1；"
							+ "非数字抛 NumberFormatException → HTTP 500）",
			example = "0")
	public Object is_update;

	@Schema(
			description =
					"审核状态（可选白名单直写：任意字符串 trim 后写入，无枚举校验；"
							+ "A 待审核/B 审核失败/C 开户失败/D 开户成功未建结算账户/E 开户与结算账户成功；"
							+ "影响后续 modify 的 D/E 判定的是库中原值而非本次入参）",
			example = "A")
	public String audit_state;

	@Schema(description = "审核结果描述（可选白名单直写：trim 后写入）", example = "")
	public String audit_desc;

	@Schema(description = "错误描述（可选白名单直写：trim 后写入）", example = "")
	public String error_info;

	@Schema(
			description =
					"创建时间 Unix 秒（可选白名单直写：Number 或数字字符串转 int 覆盖原 created；"
							+ "非数字抛 NumberFormatException → HTTP 500）",
			example = "1700000000")
	public Object created;
}