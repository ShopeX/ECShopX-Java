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
 * 仅 OpenAPI 文档；创建个人用户请求体（{@code @FlexibleBody Map}，必填）。
 * 证据：{@code UserIndvController.create} → {@code UserIndvCreateService.create}
 * （validateActionRules → checkIndvCertAndRegions → 三表 insert）。
 * body 的 company_id 被 JWT 覆盖忽略；card_type 仅用于「=1 时 cert_no 必填」判断，落库卡类型恒 "1"（对私）；
 * card_regions_id 仅接受 2 元素数组（逗号字符串不支持），拆为 prov_id/area_id。
 */
@Schema(
		name = "BsPayUserIndvCreateBody",
		description =
				"创建个人用户请求体（12 个被读取键；7 无条件必填 + 2 条件必填（cert_no/cert_end_date）"
						+ "+ 3 可选（card_type/bank_code/branch_name）；company_id 入参被忽略，落库卡类型恒 1 对私）")
public class BsPayUserIndvCreateBodyDoc {

	@Schema(
			description = "个人姓名（trim 后非空，否则「个人姓名必填」；同时作为结算卡持卡人姓名与开户申请 user_name）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "李四")
	public String name;

	@Schema(
			description =
					"结算银行账户类型（Number intValue==1 或字符串 \"1\" 时 cert_no 必填；其他值不报错；"
							+ "本接口落库卡类型恒为 \"1\" 对私，入参值不持久化）",
			example = "1")
	public Object card_type;

	@Schema(
			description =
					"个人身份证号（trim；card_type=1 时必填，空报「个人身份证号必填」；非空时须匹配 18 位身份证正则"
							+ "（省份码+19/20 世纪出生年月日+顺序码+校验位，末位数字或 X），否则「身份证号码格式错误」；"
							+ "同时写入结算卡 cert_no）",
			example = "31010119851212001X")
	public String cert_no;

	@Schema(
			description =
					"个人身份证有效期类型（整数或数字字符串；校验阶段仅允许 0 非长期有效 / 1 长期有效，"
							+ "其他值报「个人身份证有效期类型格式错误」；缺失「个人身份证有效期类型必填」）；"
							+ "=0 时 cert_end_date 必填；同时写结算卡 cert_validity_type",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object cert_validity_type;

	@Schema(
			description = "个人身份证有效期起始日期（yyyyMMdd 字符串；空报「个人身份证有效期起始日期必填」；不校验日期格式；同时写结算卡）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "20160101")
	public String cert_begin_date;

	@Schema(
			description = "个人身份证有效期截止日期（yyyyMMdd；cert_validity_type=0 时必填，空报「个人身份证有效期截止日期必填」；同时写结算卡）",
			example = "20360101")
	public String cert_end_date;

	@Schema(
			description = "个人手机号（trim 后长度必须 11 位否则「手机号格式错误」；不校验数字）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String mobile_no;

	@Schema(
			description = "结算银行卡号（trim 后非空，否则「银行卡号必填」；不校验格式）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6217000010012345678")
	public String card_no;

	@Schema(
			description =
					"开户行所在省市 id（**仅接受 2 元素数组**：省/市，逗号字符串不支持；缺失报「银行卡开户地区必填」，"
							+ "非数组/非 2 元素/含空段报「开户行所在省市格式错误」；拆为 prov_id/area_id 落库）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"310000\",\"310100\"]")
	public List<String> card_regions_id;

	@Schema(description = "结算卡银行号（可选；trim 后原样落库，本接口不校验必填）", example = "")
	public String bank_code;

	@Schema(description = "结算卡支行名称（可选；trim 后原样落库，本接口不校验必填）", example = "")
	public String branch_name;

	@Schema(
			description = "银行预留手机号（trim 后长度必须 11 位否则「银行预留手机号格式错误」；不校验数字；写结算卡 mp）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13900139000")
	public String mp;
}