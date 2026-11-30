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

package cn.shopex.ecshopx.ali.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取支付宝小程序设置成功信封，对应运行时 {@code ApiResult.ok(Map)}。
 * data 两形态：已配置为 {@code AliMiniAppSettingRowMapper.toSnakeRow} 11 键（含 setting_id/company_id）；
 * 未配置为 9 键默认模板（无 setting_id/company_id，api_sign_method=key 其余空串）。
 * 结果缓存于 Redis CACHE:ALI:MINI:APP:{company_id}，命中缓存原样返回。
 */
@Schema(name = "AliMiniAppSettingInfoSuccessEnvelope")
public class AliMiniAppSettingInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付宝小程序设置（已配置 11 键；未配置 9 键默认模板，见 default example）")
	public AliMiniAppSettingInfoDataDoc data;

	@Schema(name = "AliMiniAppSettingInfoData")
	public static class AliMiniAppSettingInfoDataDoc {

		@Schema(description = "配置 id（仅已配置形态存在）", example = "1")
		public Long setting_id;

		@Schema(description = "公司 id（仅已配置形态存在）", example = "1")
		public Long company_id;

		@Schema(description = "支付宝小程序 appid（未配置空串）", example = "2021000000000000")
		public String authorizer_appid;

		@Schema(
				description = "应用私钥（敏感字段原样返回；示例为占位演示值，勿在任何环境使用；未配置空串）",
				example = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7demo0private0key0do0not0use")
		public String merchant_private_key;

		@Schema(description = "api 签名方式：key 公钥 / cert 证书（未配置默认 key）", example = "key")
		public String api_sign_method;

		@Schema(description = "支付宝公钥证书文件路径（cert 方式；未配置空串）", example = "")
		public String alipay_cert_path;

		@Schema(description = "支付宝根证书文件路径（cert 方式；未配置空串）", example = "")
		public String alipay_root_cert_path;

		@Schema(description = "应用公钥证书文件路径（cert 方式；未配置空串）", example = "")
		public String merchant_cert_path;

		@Schema(
				description = "支付宝公钥字符串（key 方式；示例为占位演示值，勿在任何环境使用；未配置空串）",
				example = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA-demo-public-key-do-not-use")
		public String alipay_public_key;

		@Schema(description = "支付类接口异步通知接收服务地址（未配置空串）", example = "")
		public String notify_url;

		@Schema(description = "AES 密钥（敏感字段原样返回；未配置空串）", example = "")
		public String encrypt_key;
	}
}