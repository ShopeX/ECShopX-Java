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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取全部配置成功信封，对应
 * {@code ApiResult.ok(AllSettingsAggregateService.getAllSetting(companyId))}：
 * data 恒 17 个顶层键（LinkedHashMap 固定顺序），全部走各 Redis 读分支/空 merged。
 * 证据：{@code AllSettingsAggregateService.getAllSetting}（:81-107）。
 * 各分支失败行为不同：nostores/dianwu/item_price/category_style/open_distributor_divided
 * 读取・解析异常抛 ResourceException（HTTP 200+422，见 CompanysBizFailEnvelope）；
 * traderate/cancel 的 Redis 读取异常未捕获（→500）；
 * traderate/share JSON 解析失败与 category_style 损坏时对应键为 null；
 * invoice_setting 未设置/异常时为 []（空数组）。
 * 注：springdoc 2.8.13 对 $ref/oneOf/对象组件会剥离 nullable=true（实测字段级、类级均不生效），
 * 故 null 形态以各键 description 说明；[] 形态用 oneOf 空数组组件表达。
 */
@Schema(name = "CompanysAllSettingsGetSuccessEnvelope")
public class CompanysAllSettingsGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "全部配置聚合（恒 17 个顶层键，CompanysAllSettingsGetData）")
	public CompanysAllSettingsGetDataDoc data;

	@Schema(
			name = "CompanysAllSettingsGetData",
			description = "17 个固定顶层键（顺序即 LinkedHashMap 插入顺序）；各子对象键集合见对应组件")
	public static class CompanysAllSettingsGetDataDoc {

		@Schema(
				description = "交易评价设置（TradeRateSettingRedisService.rateSetting 读分支；"
						+ "存储 Map 透传，写侧仅 rate_status 一键；**JSON 解析失败时整键为 null**；"
						+ "Redis 读取异常未捕获 → HTTP 500）",
				oneOf = {CompanysAllSettingsTradeRateDataDoc.class})
		public Object traderate_setting;

		@Schema(
				description = "分销参数设置（ShareParametersSettingRedisService.read；存储 Map 透传，"
						+ "写侧仅 distributor_param_status 一键；**根非对象/解析失败时整键为 null**；"
						+ "Redis 异常静默归缺省）",
				oneOf = {CompanysAllSettingsShareParametersDataDoc.class})
		public Object share_parameters_setting;

		@Schema(description = "会员登录白名单（WhitelistSettingRedisService.getMergedConfig(null)；"
				+ "非透传，恒 2 键；异常静默归 {false, 默认文案}）")
		public CompanysWhitelistSettingGetSuccessEnvelopeDoc.CompanysWhitelistSettingGetDataDoc whitelist_setting;

		@Schema(description = "自提码设置（恒 1 键 pickupcode_status，缺省 false）")
		public CompanysPickupcodeSettingSuccessEnvelopeDoc.CompanysPickupcodeSettingDataDoc pickupcode_setting;

		@Schema(description = "赠品设置（GiftSettingRedisService.getGiftSetting；存储 Map 透传，"
				+ "写侧仅 2 键布尔；异常静默归 {两键:false}）")
		public CompanysGiftSettingGetSuccessEnvelopeDoc.CompanysGiftSettingGetDataDoc gift_setting;

		@Schema(description = "自提送 OMS 设置（恒 1 键 ziti_send_oms，缺省 false）")
		public CompanysSendOmsSettingGetSuccessEnvelopeDoc.CompanysSendOmsSettingGetDataDoc sendoms_setting;

		@Schema(description = "前端店铺展示设置（NostoresSettingRedisService.readSetting；存储 Map 透传"
				+ "（POST 整 merged map 写入）；缺失/空白仅 {nostores_status:false}；"
				+ "读取/解析异常 → HTTP 200+422「无店铺展示设置读写失败」）")
		public CompanysNostoresSettingGetSuccessEnvelopeDoc.CompanysNostoresSettingGetDataDoc nostores_setting;

		@Schema(description = "充值设置（恒 1 键 recharge_status，**缺省 true**）")
		public CompanysRechargeSettingSuccessEnvelopeDoc.CompanysRechargeSettingDataDoc recharge_setting;

		@Schema(description = "交易取消设置（TradeCancelSettingRedisService.getCancelSetting；"
				+ "存储 Map 透传，写侧仅 repeat_cancel 一键；缺失/解析失败静默归 {repeat_cancel:false}；"
				+ "Redis 读取异常未捕获 → HTTP 500）")
		public CompanysAllSettingsCancelDataDoc cancel_setting;

		@Schema(description = "商品库存显示设置（非透传，恒 1 键 item_store_status，缺省/异常 true）")
		public CompanysItemStoreSettingSuccessEnvelopeDoc.CompanysItemStoreSettingDataDoc item_store_setting;

		@Schema(description = "商品销量显示设置（非透传，恒 1 键 item_sales_status，缺省/异常 true）")
		public CompanysItemSalesSettingSuccessEnvelopeDoc.CompanysItemSalesSettingDataDoc item_sales_setting;

		@Schema(
				description = "发票设置（InvoiceSettingRedisService.getInvoiceSetting，返回 Object："
						+ "非空 JSON 对象原样透传（写侧 11 键白名单，见 CompanysInvoiceSettingGetData）；"
						+ "**缺失/非对象/空对象/读取或解析异常 → []（空数组，非对象）**）",
				oneOf = {
					CompanysInvoiceSettingGetSuccessEnvelopeDoc.CompanysInvoiceSettingGetDataDoc.class,
					CompanysAllSettingsInvoiceEmptyArrayDoc.class
				})
		public Object invoice_setting;

		@Schema(description = "店务端设置（DianwuSettingRedisService.getDianwuSetting；存储 Map 透传，"
				+ "写侧仅 dianwu_show_status 一键；缺失/损坏归 {dianwu_show_status:false}；"
				+ "Redis 读取异常 → HTTP 200+422「获取店务端设置失败」）")
		public CompanysDianwuSettingGetSuccessEnvelopeDoc.CompanysDianwuSettingGetDataDoc dianwu_setting;

		@Schema(description = "商品价格显示设置（非透传，恒三页固定顺序 cart_page/order_page/item_page，"
				+ "多余键丢弃；读取异常/JSON 损坏 → HTTP 200+422 专属文案）")
		public CompanysItemPriceSettingGetSuccessEnvelopeDoc.CompanysItemPriceSettingGetDataDoc item_price_setting;

		@Schema(
				description = "分类页样式（CategoryPageSettingRedisService.getCategoryPageSetting，返回 Object："
						+ "正常仅 {style}（category/items）；对象/数组根原样透传（数组为防御分支，正常写入不可达）；"
						+ "**解析失败/标量/null 根 → 整键 null**；Redis 读取异常 → HTTP 200+422「获取分类页设置失败」）",
				oneOf = {
					CompanysCategoryPageSettingGetSuccessEnvelopeDoc.CompanysCategoryPageSettingGetDataDoc.class
				})
		public Object category_style;

		@Schema(description = "医药行业设置（CompanysPharmaIndustrySettingReadService.getMedicineSetting；"
				+ "缺省恒 3 键；命中且非 kuaizhen580 → 存储透传（正常仅 2 键，无 kuaizhen580_config）；"
				+ "命中 kuaizhen580 → 透传 + kuaizhen580_config 恒有（DB 覆盖/补齐 3 键））")
		public CompanysAllSettingsMedicineDataDoc medicine_setting;

		@Schema(description = "店铺隔离白名单（OpenDistributorDividedSettingRedisService.getOpenDistributorDivided；"
				+ "取存储根下 open_distributor_divided 内层对象全部键透传；"
				+ "缺失/内层非对象归 {status:false,template_id:0}；"
				+ "读取/解析异常 → HTTP 200+422「店铺隔离白名单设置读写失败」）")
		public CompanysOpenDividedSettingReadSuccessEnvelopeDoc.CompanysOpenDividedSettingReadDataDoc
				open_distributor_divided;
	}

	@Schema(
			name = "CompanysAllSettingsTradeRateData",
			description = "交易评价设置（存储 Map 透传：写侧仅 rate_status 一键，遗留/外部写入可引入其余键；"
					+ "JSON 解析失败时聚合响应中整键为 null）")
	public static class CompanysAllSettingsTradeRateDataDoc {

		@Schema(
				description = "交易评价开关（写侧仅写布尔；Redis 缺失/空白 → {rate_status:false}）",
				example = "false")
		public Boolean rate_status;
	}

	@Schema(
			name = "CompanysAllSettingsShareParametersData",
			description = "分销参数设置（存储 Map 透传：写侧仅 distributor_param_status 一键，"
					+ "遗留/外部写入可引入其余键；根非对象/解析失败时聚合响应中整键为 null）")
	public static class CompanysAllSettingsShareParametersDataDoc {

		@Schema(
				description = "分销参数开关（写侧仅写布尔；Redis 异常/缺失/空白 → {distributor_param_status:false}）",
				example = "false")
		public Boolean distributor_param_status;
	}

	@Schema(
			name = "CompanysAllSettingsCancelData",
			description = "交易取消设置（存储 Map 透传：写侧仅 repeat_cancel 一键，遗留/外部写入可引入其余键；"
					+ "Redis key tradeCancelSetting:{sha1(companyId)} 为共享存储）")
	public static class CompanysAllSettingsCancelDataDoc {

		@Schema(
				description = "允许重复取消（恒有；归一：Boolean 原样 / Number 非 0 /"
						+ " \"true\" 忽略大小写或 \"1\" → true，其余 false；缺失/解析失败缺省 false）",
				example = "false")
		public Boolean repeat_cancel;
	}

	@Schema(
			name = "CompanysAllSettingsMedicineData",
			description = "医药行业设置（读侧三分支：缺省恒 3 键；命中非 kuaizhen580 → 存储透传"
					+ "（写侧仅 is_pharma_industry/use_third_party_system 2 键）；命中 kuaizhen580 →"
					+ " 透传 + kuaizhen580_config 恒有。透传分支可含遗留/外部写入的其余键）")
	public static class CompanysAllSettingsMedicineDataDoc {

		@Schema(
				description = "是否医药行业（**类型随存储透传**：保存入参原样回显 Boolean/Number/String；"
						+ "缺省分支为 Integer 0）",
				example = "0")
		public Object is_pharma_industry;

		@Schema(
				description = "第三方系统标识（保存时 trim；\"kuaizhen580\" 触发快诊配置补齐分支；缺省空串）",
				example = "")
		public String use_third_party_system;

		@Schema(description = "快诊 580 配置（缺省分支与 kuaizhen580 分支恒有；"
				+ "**命中非 kuaizhen580 分支无此键**；Redis 写侧从不写此键，来自遗留数据防御透传 + DB 覆盖）")
		public CompanysAllSettingsKuaizhen580ConfigDoc kuaizhen580_config;
	}

	@Schema(
			name = "CompanysAllSettingsKuaizhen580Config",
			description = "快诊 580 配置（存储内层键透传 + DB company_rel_kuaizhen 覆盖/补齐恒 3 键）")
	public static class CompanysAllSettingsKuaizhen580ConfigDoc {

		@Schema(description = "快诊 clientId（DB 覆盖；缺省空串）", example = "")
		public String client_id;

		@Schema(description = "快诊 clientSecret（DB 覆盖；缺省空串）", example = "")
		public String client_secret;

		@Schema(description = "快诊门店 id（DB 覆盖；缺省 0）", example = "0")
		public Long kuaizhen_store_id;
	}

	@Schema(
			name = "CompanysAllSettingsInvoiceEmptyArray",
			description = "发票设置空数组形态：**恒 []**（未设置/根非对象/空对象/读取或解析异常时"
					+ " Collections.emptyList()，非对象）")
	public static class CompanysAllSettingsInvoiceEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}