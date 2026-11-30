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
 * 仅 OpenAPI 文档；保存支付宝小程序设置请求体（控制器白名单 10 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * company_id 由 JWT 覆写，不接受入参。
 */
@Schema(name = "AliMiniAppSettingSaveBody", description = "保存支付宝小程序设置入参（白名单 10 键）")
public class AliMiniAppSettingSaveBodyDoc {

	@Schema(
			description =
					"配置 id（可选；null/空白/\"0\"/0 视为未填：已有配置时沿用本公司配置、无配置时新建；"
							+ "非空时须等于本公司配置 id，否则「无权操作该小程序配置」（HTTP 200 + 403）；非整数报「setting_id 格式错误」）",
			example = "1")
	public Object setting_id;

	@Schema(
			description =
					"支付宝小程序 appid（必填非空白，否则「authorizer_appid 必填」；已被其他公司绑定报"
							+ "「当前小程序appId已被绑定，不能重复绑定」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "2021000000000000")
	public String authorizer_appid;

	@Schema(
			description = "应用私钥（必填非空白，否则「merchant_private_key 必填」；示例为占位演示值，勿在任何环境使用）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7demo0private0key0do0not0use")
	public String merchant_private_key;

	@Schema(
			description = "api 签名方式（必填）：key 公钥 / cert 证书；其他值报「api_sign_method 参数错误，只能为【key,cert】中的一种」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "key")
	public String api_sign_method;

	@Schema(description = "支付宝公钥证书文件路径（可选；键出现即写入，null 写 null）", example = "")
	public String alipay_cert_path;

	@Schema(description = "支付宝根证书文件路径（可选；键出现即写入）", example = "")
	public String alipay_root_cert_path;

	@Schema(description = "应用公钥证书文件路径（可选；键出现即写入）", example = "")
	public String merchant_cert_path;

	@Schema(
			description = "支付宝公钥字符串（可选，key 方式；键出现即写入；示例为占位演示值，勿在任何环境使用）",
			example = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA-demo-public-key-do-not-use")
	public String alipay_public_key;

	@Schema(description = "支付类接口异步通知接收服务地址（可选；键出现即写入）", example = "")
	public String notify_url;

	@Schema(description = "AES 密钥（可选，敏感字段；键出现即写入）", example = "")
	public String encrypt_key;
}