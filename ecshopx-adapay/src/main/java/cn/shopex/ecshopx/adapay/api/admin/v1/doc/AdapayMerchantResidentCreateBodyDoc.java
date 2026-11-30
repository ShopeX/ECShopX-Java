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
 * 仅 OpenAPI 文档；商户入驻申请请求字段（{@code @FlexibleBody Map}，不改运行时签名）。
 * 证据：{@code AdapayMerchantResidentCreateService.apply} 读取的 9 键 +
 * parseAndNormalizeAddValueList 渠道归一。
 * 注意现状：组装出站参数后恒抛「暂不支持开户流程」，本接口当前不可能返回成功。
 */
@Schema(
		name = "AdapayMerchantResidentCreateBody",
		description = "商户入驻字段（JSON 或 form 双通道）；文本键 toString+trim；校验失败 HTTP 200 + Dingo 422")
public class AdapayMerchantResidentCreateBodyDoc {

	@Schema(
			description = "费率类型：01 标准费率线上 / 02 标准费率线下；必填，否则「费率类型必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"01", "02"},
			example = "01")
	public String fee_type;

	@Schema(
			description =
					"微信经营类目（商户种类名称，如 企业/个体户/小微商户/政府事业单位/其他组织）；必填；"
							+ "按 fee_type+名称查 adapay_wx_business_category 换取类目 id，查无报「微信经营类目不存在」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "企业")
	public String wx_category;

	@Schema(
			description = "入驻模式：1 服务商模式；必填，否则「入驻模式必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public String model_type;

	@Schema(
			description =
					"商户种类：1 政府机构 / 2 国营企业 / 3 私营企业 / 4 外资企业 / 5 个体工商户 / 7 事业单位 / 8 小微；"
							+ "必填，否则「商户种类必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "3")
	public String mer_type;

	@Schema(
			description = "省份编码（六位码，adapay_regions_third）；必填，否则「省份必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "310000")
	public String province_code;

	@Schema(
			description = "城市编码（六位码）；必填，否则「城市必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "310100")
	public String city_code;

	@Schema(
			description = "区县编码（六位码）；必填，否则「区县必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "310114")
	public String district_code;

	@Schema(
			description = "手续费扣除方式：I 内扣 / O 外扣；必填，否则「手续费扣除方式必填」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"I", "O"},
			example = "I")
	public String adapay_fee_mode;

	@Schema(
			description =
					"支付渠道配置；必填（null/空白「支付渠道配置信息必填」）。对象或 JSON 字符串；空数组归一为 {}，"
							+ "非空数组报「未支持支付渠道」。固定渠道键：wx_lite（须 appid，缺失报「小程序appi必填」，"
							+ "并自动补 wx_pub={appid}）；wx_pub（须 appid+path，缺失报「公众号appi必填」/「授权目录必填」）；"
							+ "alipay / alipay_wap / alipay_qr（值归一为空串）；其余键报「未支持支付渠道」。"
							+ "示例 appid 为演示形态",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "{\"wx_lite\":{\"appid\":\"wx1234567890abcdef\"},\"alipay\":\"\"}")
	public Object add_value_list;
}