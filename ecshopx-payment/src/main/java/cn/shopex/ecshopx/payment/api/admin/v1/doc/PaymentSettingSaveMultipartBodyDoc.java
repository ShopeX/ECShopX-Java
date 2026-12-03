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


package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付配置保存 multipart/form-data 全量 schema（标量键同 PaymentSettingSaveBody
 * + 7 文件 part：cert/cert_key〔wxpay，文件名精确校验〕、pfx_file/ca_pfx_file/oca31_pfx_file〔hfpay〕、
 * rsa_private/rsa_public〔chinaumspay 平台级写磁盘〕；PaymentSettingInputResolver.FILE_KEYS:35-37）。
 */
@Schema(name = "PaymentSettingSaveMultipartBody")
public class PaymentSettingSaveMultipartBodyDoc {

	@Schema(description = "支付方式（**必填**；11 类：wxpay/alipay/paypal/point_pay/hfpay/adapay/offline_pay/chinaumspay/bspay/icbcpay/doumen_intl；缺失/未知 → 嵌入 422「暂时不支持」）", example = "alipay")
	public String pay_type;

	@Schema(description = "店铺 ID（可选缺省 0；**distributor 会话强制用 JWT distributor_id 覆盖**；越权 → Forbidden「无权限」嵌入 403）", example = "0")
	public Object distributor_id;

	@Schema(description = "是否开启（各分支归一化不同：alipay/adapay/bspay/chinaumspay/paypal/doumen_intl 严格 \"true\"；icbc Boolean/1/\"true\"/\"1\"；wxpay/hfpay/offline 宽松；**开启 doumen_intl 会关闭其它全部渠道**；斗门已开启时开启其它渠道 → 嵌入 422「请先关闭斗门国际收银台」〔point_pay 除外〕）", example = "true")
	public Object is_open;

	@Schema(description = "语言（仅 offline_pay 消费；缺省 zh-CN；pay_name 语言覆盖键）", example = "zh-CN")
	public String country_code;

	@Schema(description = "【point_pay 分支唯一消费键】积分优先支付（前导数字宽松取整，Boolean → 0/1；其余键忽略；返回整份积分规则）", example = "0")
	public Object point_pay_first;

	@Schema(description = "【wxpay/alipay/adapay】应用 appid（wxpay/alipay 保存必填「公众账号ID不能为空」〔alipay 无必填校验，仅 wxpay〕）", example = "wx1234567890")
	public Object app_id;

	@Schema(description = "【wxpay】商户号（保存必填「商户号不能为空」）", example = "1900000001")
	public Object merchant_id;

	@Schema(description = "【wxpay】API 密钥（保存必填「API密钥不能为空」）", example = "APIKEY32CHARS")
	public Object key;

	@Schema(description = "【wxpay】服务商模式（\"true\" 时服务商两键必填「开启特约商户服务商APPID和服务商商户号必填！」）", example = "false")
	public Object is_servicer;

	@Schema(description = "【wxpay】服务商商户号", example = "")
	public Object servicer_merchant_id;

	@Schema(description = "【wxpay】服务商 appid", example = "")
	public Object servicer_app_id;

	@Schema(description = "【wxpay】APP 应用 appid", example = "")
	public Object app_app_id;

	@Schema(description = "【alipay/icbcpay】应用私钥（alipay 非空时校验「私钥内容无效」）", example = "")
	public Object private_key;

	@Schema(description = "【alipay】支付宝公钥", example = "")
	public Object ali_public_key;

	@Schema(description = "【paypal】client_id", example = "")
	public Object client_id;

	@Schema(description = "【paypal】client_secret", example = "")
	public Object client_secret;

	@Schema(description = "【paypal】沙箱模式", example = "")
	public Object sandbox;

	@Schema(description = "【paypal】Webhook ID", example = "")
	public Object webhook_id;

	@Schema(description = "【hfpay】汇付商户号", example = "")
	public Object mer_cust_id;

	@Schema(description = "【hfpay】汇付账户号", example = "")
	public Object acct_id;

	@Schema(description = "【hfpay】证书密码", example = "")
	public Object pfx_password;

	@Schema(description = "【adapay】测试 API key", example = "")
	public Object test_api_key;

	@Schema(description = "【adapay】生产 API key", example = "")
	public Object live_api_key;

	@Schema(description = "【adapay】RSA 私钥", example = "")
	public Object rsa_private_key;

	@Schema(description = "【adapay/bspay】支付渠道", example = "")
	public Object pay_channel;

	@Schema(description = "【adapay/bspay】微信手续费类型", example = "")
	public Object wxpay_fee_type;

	@Schema(description = "【adapay/bspay】微信公众号线上开关", example = "")
	public Object wx_pub_online;

	@Schema(description = "【adapay】微信公众号线下开关", example = "")
	public Object wx_pub_offline;

	@Schema(description = "【adapay/bspay】微信小程序线上开关", example = "")
	public Object wx_lite_online;

	@Schema(description = "【adapay】微信小程序线下开关", example = "")
	public Object wx_lite_offline;

	@Schema(description = "【adapay】微信扫码开关", example = "")
	public Object wx_scan;

	@Schema(description = "【bspay】微信二维码线上开关", example = "")
	public Object wx_qr_online;

	@Schema(description = "【adapay/bspay】支付宝手续费类型", example = "")
	public Object alipay_fee_type;

	@Schema(description = "【adapay/bspay】支付宝二维码线上开关", example = "")
	public Object alipay_qr_online;

	@Schema(description = "【adapay】支付宝二维码线下开关", example = "")
	public Object alipay_qr_offline;

	@Schema(description = "【adapay】支付宝扫码开关", example = "")
	public Object alipay_scan;

	@Schema(description = "【adapay】支付宝小程序线上开关", example = "")
	public Object alipay_lite_online;

	@Schema(description = "【adapay】支付宝小程序线下开关", example = "")
	public Object alipay_lite_offline;

	@Schema(description = "【adapay/bspay】支付宝 JSAPI 开关", example = "")
	public Object alipay_call;

	@Schema(description = "【adapay】支付宝线下 B2B 开关", example = "")
	public Object ali_pub_off_b2b;

	@Schema(description = "【adapay】支付宝线上 B2B 开关", example = "")
	public Object ali_pub_online_b2b;

	@Schema(description = "【offline_pay】支付名称（非空白写语言覆盖键；空白缺省「线下支付」）", example = "线下支付")
	public Object pay_name;

	@Schema(description = "【offline_pay】支付提示（缺省空串）", example = "")
	public Object pay_tips;

	@Schema(description = "【offline_pay】支付说明（缺省空串）", example = "")
	public Object pay_desc;

	@Schema(description = "【offline_pay】自动取消小时数（**<1 → 嵌入 422「订单自动取消时间不能小于1小时」**）", example = "24")
	public Object auto_cancel_time;

	@Schema(description = "【chinaumspay】商户号（空白回退已存值，仍空 → 嵌入 422「商户号不能为空」）", example = "")
	public Object mid;

	@Schema(description = "【chinaumspay】终端号", example = "")
	public Object tid;

	@Schema(description = "【chinaumspay】企业 ID", example = "")
	public Object enterpriseid;

	@Schema(description = "【chinaumspay】费率（仅平台级写入，缺省 \"0\"）", example = "0")
	public Object rate;

	@Schema(description = "【chinaumspay】密码（仅平台级）", example = "")
	public Object password;

	@Schema(description = "【chinaumspay】开户行名（仅平台级）", example = "")
	public Object bank_name;

	@Schema(description = "【chinaumspay】开户行编码（仅平台级）", example = "")
	public Object bank_code;

	@Schema(description = "【chinaumspay】银行账号（仅平台级）", example = "")
	public Object bank_account;

	@Schema(description = "【bspay】系统 ID", example = "")
	public Object sys_id;

	@Schema(description = "【bspay】产品 ID", example = "")
	public Object product_id;

	@Schema(description = "【bspay】商户 RSA 私钥", example = "")
	public Object rsa_merch_private_key;

	@Schema(description = "【bspay】汇付 RSA 公钥", example = "")
	public Object rsa_huifu_public_key;

	@Schema(description = "【bspay】管理员 token 号", example = "")
	public Object admin_token_no;

	@Schema(description = "【icbcpay】工行 appid（putIfPresent 保留已存值）", example = "")
	public Object appid;

	@Schema(description = "【icbcpay】工行商户号", example = "")
	public Object mer_id;

	@Schema(description = "【icbcpay】设备信息（键名即 decive_info）", example = "")
	public Object decive_info;

	@Schema(description = "【icbcpay】工行公钥", example = "")
	public Object public_key;

	@com.fasterxml.jackson.annotation.JsonProperty("X-AccessCode")
	@Schema(description = "【doumen_intl】接入编码", example = "")
	public Object X_AccessCode;

	@com.fasterxml.jackson.annotation.JsonProperty("X-SecretKey")
	@Schema(description = "【doumen_intl】密钥", example = "")
	public Object X_SecretKey;

	@Schema(description = "【doumen_intl】应用 ID", example = "")
	public Object appId;

	@Schema(description = "【doumen_intl】回跳地址", example = "")
	public Object return_url;

	@Schema(description = "【wxpay 文件 part】apiclient_cert.pem（**文件名必须精确匹配**否则嵌入 422「请上传apiclient_cert.pem」；未上传保留已存值，最终必填「商户证书不能为空」）", type = "string", format = "binary")
	public String cert;

	@Schema(description = "【wxpay 文件 part】apiclient_key.pem（同上「请上传apiclient_key.pem」/「商户证书秘钥不能为空」）", type = "string", format = "binary")
	public String cert_key;

	@Schema(description = "【hfpay 文件 part】cfca.pfx 证书（Base64 存储；读取失败 → 嵌入 422「参数类型错误」）", type = "string", format = "binary")
	public String pfx_file;

	@Schema(description = "【hfpay 文件 part】CFCA_ACS_CA.cer", type = "string", format = "binary")
	public String ca_pfx_file;

	@Schema(description = "【hfpay 文件 part】CFCA_ACS_OCA31.cer", type = "string", format = "binary")
	public String oca31_pfx_file;

	@Schema(description = "【chinaumspay 文件 part】rsa_private.pfx（仅平台级写磁盘 storage chinaums 目录）", type = "string", format = "binary")
	public String rsa_private;

	@Schema(description = "【chinaumspay 文件 part】rsa_public.cer（仅平台级写磁盘）", type = "string", format = "binary")
	public String rsa_public;

}
