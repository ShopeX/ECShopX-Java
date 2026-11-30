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
 * 仅 OpenAPI 文档；商户入驻详情 data，对应
 * {@code AdapayMerchantResidentInfoService.merchantResidentInfo}：
 * 23 固定键 + 条件键 authorizer_appid / wx_category_name / province_name / city_name / district_name。
 * 查无记录时 data 为 []（空数组，见信封 example）。
 */
@Schema(name = "AdapayMerchantResidentInfoData", description = "商户入驻详情（23 固定键 + 5 条件键）")
public class AdapayMerchantResidentInfoDataDoc {

	@Schema(description = "入驻记录 id（adapay_merchant_resident.id）", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "请求 ID（merchant_resident_{company_id}_{Unix秒}；null → 空串）", example = "merchant_resident_1_1700000000")
	public String request_id;

	@Schema(description = "子商户 apiKey（null → 空串）", example = "")
	public String sub_api_key;

	@Schema(description = "费率类型：01 线上 / 02 线下（null → 空串）", example = "01")
	public String fee_type;

	@Schema(description = "应用 id（null → 空串）", example = "app-x")
	public String app_id;

	@Schema(description = "微信经营类目 id（null → 空串）", example = "756")
	public String wx_category;

	@Schema(description = "支付宝经营类目（null → 空串）", example = "")
	public String alipay_category;

	@Schema(description = "支付宝行业分类 ID（null → 空串）", example = "")
	public String cls_id;

	@Schema(description = "入驻模式：1 服务商模式（null → 空串）", example = "1")
	public String model_type;

	@Schema(description = "商户种类：1 政府机构/2 国营/3 私营/4 外资/5 个体工商户/7 事业单位/8 小微", example = "3")
	public String mer_type;

	@Schema(description = "省份编码（六位码；null → 空串）", example = "310000")
	public String province_code;

	@Schema(description = "城市编码（六位码；null → 空串）", example = "310100")
	public String city_code;

	@Schema(description = "区县编码（六位码；null → 空串）", example = "310114")
	public String district_code;

	@Schema(
			description = "支付渠道配置 JSON 字符串原样（{wx_lite:{appid},wx_pub:{appid,path},alipay:\"\"…}；null → 空串）",
			example = "{\"wx_lite\":{\"appid\":\"wx1234567890abcdef\"},\"wx_pub\":{\"appid\":\"wx1234567890abcdef\"}}")
	public String add_value_list;

	@Schema(description = "入驻状态（null → 空串）", example = "succeeded")
	public String status;

	@Schema(description = "手续费扣除方式：I 内扣 / O 外扣（null → 空串）", example = "I")
	public String adapay_fee_mode;

	@Schema(description = "支付宝审核状态（null → 空串）", example = "")
	public String alipay_stat;

	@Schema(description = "支付宝审核描述（null → 空串）", example = "")
	public String alipay_stat_msg;

	@Schema(description = "微信审核状态（null → 空串）", example = "")
	public String wx_stat;

	@Schema(description = "微信审核描述（null → 空串）", example = "")
	public String wx_stat_msg;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(
			description =
					"授权小程序 appid（条件键：add_value_list 为合法 JSON 对象且 wx_lite.appid 非空文本才出现）",
			example = "wx1234567890abcdef")
	public String authorizer_appid;

	@Schema(
			description = "微信经营类目名称（条件键：wx_category 非空白才出现；按类目 id 反查，查无空串）",
			example = "企业")
	public String wx_category_name;

	@Schema(description = "省份名称（条件键：province_code 非空白才出现；按六位码反查 adapay_regions_third，查无空串）", example = "上海")
	public String province_name;

	@Schema(description = "城市名称（条件键：city_code 非空白才出现；反查同上）", example = "上海市")
	public String city_name;

	@Schema(description = "区县名称（条件键：district_code 非空白才出现；反查同上）", example = "嘉定区")
	public String district_name;
}