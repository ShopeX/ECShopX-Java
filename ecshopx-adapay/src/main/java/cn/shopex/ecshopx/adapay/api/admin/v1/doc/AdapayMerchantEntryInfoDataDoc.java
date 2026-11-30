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
 * 仅 OpenAPI 文档；开户进件详情 data，对应
 * {@code AdapayMerchantEntryInfoService.merchantEntryInfo}（42 固定键）。
 * 查无进件时 data 为 []（空数组，见信封 example）。
 */
@Schema(name = "AdapayMerchantEntryInfoData", description = "开户进件详情（42 键；查无记录时整个 data 为 []）")
public class AdapayMerchantEntryInfoDataDoc {

	@Schema(description = "进件记录 id（adapay_merchant_entry.id）", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "请求 ID（merchant_entry_{company_id}_{Unix秒}）", example = "merchant_entry_1_1700000000")
	public String request_id;

	@Schema(description = "注册手机号（解密后明文）", example = "13800138000")
	public String usr_phone;

	@Schema(description = "联系人姓名（解密后明文）", example = "张三")
	public String cont_name;

	@Schema(description = "联系人手机号（解密后明文）", example = "13800138000")
	public String cont_phone;

	@Schema(description = "电子邮箱", example = "a@b.com")
	public String customer_email;

	@Schema(description = "商户名（小微为负责人姓名）", example = "示例科技有限公司")
	public String mer_name;

	@Schema(description = "商户名简称", example = "示例科技")
	public String mer_short_name;

	@Schema(description = "营业执照编码（三证合一码）", nullable = true, example = "91110000123456789X")
	public String license_code;

	@Schema(description = "注册地址", example = "北京市东城区示例路1号")
	public String reg_addr;

	@Schema(description = "经营地址", example = "北京市东城区示例路1号")
	public String cust_addr;

	@Schema(description = "商户电话（解密后明文）", example = "010-12345678")
	public String cust_tel;

	@Schema(description = "商户有效日期（始）YYYYMMDD", nullable = true, example = "20231127")
	public String mer_start_valid_date;

	@Schema(description = "商户有效日期（至）YYYYMMDD（长期 20991231）", nullable = true, example = "20991231")
	public String mer_valid_date;

	@Schema(description = "法人/负责人姓名（解密后明文）", example = "李四")
	public String legal_name;

	@Schema(description = "法人/负责人证件类型（0 身份证）", example = "0")
	public String legal_type;

	@Schema(description = "法人/负责人证件号（解密后明文）", example = "110101199001011234")
	public String legal_idno;

	@Schema(description = "法人/负责人手机号（解密后明文）", example = "13800138000")
	public String legal_mp;

	@Schema(description = "身份证有效期（始）YYYYMMDD", example = "20231127")
	public String legal_start_cert_id_expires;

	@Schema(description = "身份证有效期（至）YYYYMMDD", example = "20991231")
	public String legal_id_expires;

	@Schema(description = "结算银行卡号（解密后明文）", example = "622200")
	public String card_id_mask;

	@Schema(description = "结算银行 code", example = "01020000")
	public String bank_code;

	@Schema(description = "结算银行卡开户姓名（解密后明文）", example = "示例科技有限公司")
	public String card_name;

	@Schema(description = "结算银行账户类型：1 对公 / 2 对私", example = "1")
	public String bank_acct_type;

	@Schema(description = "结算银行卡省份编码", example = "0011")
	public String prov_code;

	@Schema(description = "结算银行卡地区编码", example = "1100")
	public String area_code;

	@Schema(description = "商户 RSA 公钥", nullable = true)
	public String rsa_public_key;

	@Schema(description = "商户类型：1 企业 / 2 小微", example = "1")
	public String entry_mer_type;

	@Schema(description = "测试 API Key（库值原样）", nullable = true)
	public String test_api_key;

	@Schema(description = "生产 API Key（库值原样）", nullable = true)
	public String live_api_key;

	@Schema(description = "初始密码（库值原样）", nullable = true)
	public String login_pwd;

	@Schema(description = "应用 ID 列表（库值原样字符串）", nullable = true)
	public String app_id_list;

	@Schema(description = "合同查看地址", nullable = true)
	public String sign_view_url;

	@Schema(description = "是否短信提醒", nullable = true, example = "1")
	public String is_sms;

	@Schema(description = "接口调用状态：succeeded / failed / pending", nullable = true, example = "succeeded")
	public String status;

	@Schema(description = "错误描述", nullable = true, example = "")
	public String error_msg;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "结算银行名称（按 bank_code 反查；查无空串）", example = "中国工商银行")
	public String bank_name;

	@Schema(description = "省份名称（按 prov_code 反查；查无空串）", example = "北京市")
	public String prov_name;

	@Schema(description = "地区名称（按 area_code 反查；查无空串）", example = "北京市")
	public String area_name;
}