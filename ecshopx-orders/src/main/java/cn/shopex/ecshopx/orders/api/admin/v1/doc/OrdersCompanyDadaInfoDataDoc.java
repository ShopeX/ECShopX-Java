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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；达达同城配信息响应 data（CompanyRelDadaAdminInfoService.getCompanyRelDadaInfo:66-119）。
 * 行存在时 15 行键（**freight_type/status/is_open 为 "1"/"0" 字符串**，scalarToOneZeroBitString:121-123，与 create 端点的布尔不同）；
 * 行不存在时无行键。city_list/business_list 恒在；error_message 条件键（城市列表链路异常降级时）。
 * city_list 解析顺序：Redis dada_city_list 缓存（TTL 86400s，parseCityListJson:125-140）→ 无行/source_id 空白时
 * classpath localdelivery/dada-local-cities.json（readLocalCityListFromClasspath:142-156）→ 否则达达 /api/cityCode/list
 * （fetchCityListFromDadaApi:158-188，成功后回写缓存）。**任何异常被 catch 降级**（:112-116）：city_list=[]、is_open="0"（无行时也追加）、
 * error_message=异常文案（如 达达开放平台未配置 appKey 或 appSecret / 达达接口请求失败 / 达达接口无响应 / 达达接口调用异常: {msg} /
 * {达达 msg 动态文案，缺省 达达城市列表获取失败} / invalid dada_city_list cache）——仍为 HTTP 200 成功信封，无嵌入 422。
 * business_list 为静态字典 23 固定键（DadaShopBusinessList:28-52；键为数字字符串，无法作 Java 字段名，
 * 以 Map + 全量真实 example + description 枚举表达）。
 */
@Schema(name = "OrdersCompanyDadaInfoData")
public class OrdersCompanyDadaInfoDataDoc {

	@Schema(description = "自增 ID（条件键，行存在时）", example = "1")
	public Long id;

	@Schema(description = "公司 ID（条件键，行存在时）", example = "1")
	public Long company_id;

	@Schema(description = "达达商户编号（条件键，行存在时；可 null）", example = "1239307635")
	public String source_id;

	@Schema(description = "企业全称（条件键，行存在时）", example = "示例企业有限公司")
	public String enterprise_name;

	@Schema(description = "企业地址（条件键，行存在时）", example = "示例路 1 号")
	public String enterprise_address;

	@Schema(description = "商户手机号（条件键，行存在时）", example = "13800000000")
	public String mobile;

	@Schema(description = "商户城市名称（条件键，行存在时）", example = "上海市")
	public String city_name;

	@Schema(description = "联系人姓名（条件键，行存在时）", example = "张三")
	public String contact_name;

	@Schema(description = "联系人电话（条件键，行存在时）", example = "13900000000")
	public String contact_phone;

	@Schema(description = "邮箱地址（条件键，行存在时）", example = "shop@example.com")
	public String email;

	@Schema(description = "运费承担方（条件键，行存在时；**\"1\"/\"0\" 字符串**：0 商家承担 / 1 买家承担）", example = "0")
	public String freight_type;

	@Schema(description = "创建时间（Unix 秒；条件键，行存在时）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；条件键，行存在时）", example = "1700000000")
	public Integer updated;

	@Schema(description = "开通状态（条件键，行存在时；**\"1\"/\"0\" 字符串**：0 未开通过 / 1 已开通过）", example = "0")
	public String status;

	@Schema(description = "是否开启（**\"1\"/\"0\" 字符串**；行存在时取行值；行不存在或城市列表链路异常降级时恒 \"0\"）", example = "1")
	public String is_open;

	@Schema(description = "城市列表（恒在；元素 cityName/cityCode 字符串；Redis 缓存 → 本地 classpath 字典 → 达达 API；异常降级为 []）")
	public List<OrdersCompanyDadaInfoCityRowDoc> city_list;

	@Schema(
			description = "达达商户经营类目字典（恒在；静态 23 固定键：1 食品小吃 / 2 饮料 / 3 鲜花绿植 / 8 文印票务 / 9 便利店 / "
					+ "13 水果生鲜 / 19 同城电商 / 20 医药 / 21 蛋糕 / 24 酒品 / 25 小商品市场 / 26 服装 / 27 汽修零配 / 28 数码家电 / "
					+ "29 小龙虾 / 50 个人 / 51 火锅 / 53 个护美妆 / 55 母婴 / 57 家居家纺 / 59 手机 / 61 家装 / 5 其他；"
					+ "证据 DadaShopBusinessList:28-52；键为数字字符串，example 为全量真实字典）",
			example = "{\"1\":\"食品小吃\",\"2\":\"饮料\",\"3\":\"鲜花绿植\",\"8\":\"文印票务\",\"9\":\"便利店\","
					+ "\"13\":\"水果生鲜\",\"19\":\"同城电商\",\"20\":\"医药\",\"21\":\"蛋糕\",\"24\":\"酒品\","
					+ "\"25\":\"小商品市场\",\"26\":\"服装\",\"27\":\"汽修零配\",\"28\":\"数码家电\",\"29\":\"小龙虾\","
					+ "\"50\":\"个人\",\"51\":\"火锅\",\"53\":\"个护美妆\",\"55\":\"母婴\",\"57\":\"家居家纺\","
					+ "\"59\":\"手机\",\"61\":\"家装\",\"5\":\"其他\"}")
	public Map<String, String> business_list;

	@Schema(description = "错误文案（条件键，城市列表链路异常降级时；异常 message，null 归一空串）", example = "达达开放平台未配置 appKey 或 appSecret")
	public String error_message;

	/** 城市行。证据：parseCityListJson:131-137 / readLocalCityListFromClasspath:148-152 / fetchCityListFromDadaApi:178-183（缺失归一空串）。 */
	@Schema(name = "OrdersCompanyDadaInfoCityRow")
	public static class OrdersCompanyDadaInfoCityRowDoc {

		@Schema(description = "城市名（缺失归一空串）", example = "上海")
		public String cityName;

		@Schema(description = "城市区号（缺失归一空串）", example = "021")
		public String cityCode;
	}
}