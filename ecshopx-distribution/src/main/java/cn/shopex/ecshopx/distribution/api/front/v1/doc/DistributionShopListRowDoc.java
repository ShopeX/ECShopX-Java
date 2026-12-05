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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 店铺列表行（formatStoreRow 79 键 + 条件 distance 三件套 + *_lang 8 种 + sort_id/distributor_category_name
 * + show_* 条件块 tagList/discountCardList/marketingActivityList/sales_count/scoreList/itemList）。
 * mobile/contact 解密明文；type=0 无坐标无默认地址 → is_recommend=1。
 */
@Schema(name = "DistributionShopListRow", description = "店铺列表行（79 固定键 + 条件键）")
public class DistributionShopListRowDoc {

	@Schema(description = "店铺（分销员）ID", example = "1")
	public Long distributor_id;

	@Schema(description = "父店铺 ID（缺省 0）", example = "0")
	public Long shop_id;

	@Schema(description = "是否分销员（Boolean）", example = "false")
	public Boolean is_distributor;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "手机号", nullable = true, example = "13800000000")
	public String mobile;

	@Schema(description = "地址", nullable = true, example = "世纪大道100号")
	public String address;

	@Schema(description = "门牌号", nullable = true)
	public String house_number;

	@Schema(description = "店铺名称", nullable = true, example = "张三店铺")
	public String name;

	@Schema(description = "名称首字母（缺省空串）", example = "Z")
	public String first_letter;

	@Schema(description = "自动同步商品（Boolean）", example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "店铺 logo", nullable = true)
	public String logo;

	@Schema(description = "联系电话（缺省「0」）", example = "0")
	public String contract_phone;

	@Schema(description = "店铺 banner", nullable = true)
	public String banner;

	@Schema(description = "联系人", nullable = true, example = "张三")
	public String contact;

	@Schema(description = "有效状态（字符串：true/false/closed/1/0/delete）", example = "true")
	public String is_valid;

	@Schema(description = "经度", nullable = true, example = "121.47")
	public String lng;

	@Schema(description = "纬度", nullable = true, example = "31.23")
	public String lat;

	@Schema(description = "子店铺数（缺省 0）", example = "0")
	public Integer child_count;

	@Schema(description = "是否默认店铺（Boolean）", example = "false")
	public Boolean is_default;

	@Schema(description = "是否审核商品（Boolean）", example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "是否自提（Boolean）", example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否平台门店购（Boolean）", example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "区域 ID（JSON 解码列表，可 null）", nullable = true)
	public Object regions_id;

	@Schema(description = "区域（JSON 解码列表，可 null）", nullable = true)
	public Object regions;

	@Schema(description = "是否国内（缺省 1）", example = "1")
	public Integer is_domestic;

	@Schema(description = "是否直营店（缺省 1）", example = "1")
	public Integer is_direct_store;

	@Schema(description = "省", nullable = true, example = "上海市")
	public String province;

	@Schema(description = "是否配送（Boolean）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "市", nullable = true, example = "上海市")
	public String city;

	@Schema(description = "区", nullable = true, example = "浦东新区")
	public String area;

	@Schema(description = "营业时间", nullable = true, example = "09:00-21:00")
	public String hour;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long updated;

	@Schema(description = "店铺编码", nullable = true, example = "SC001")
	public String shop_code;

	@Schema(description = "企业微信部门 ID（缺省 0）", example = "0")
	public Integer wechat_work_department_id;

	@Schema(description = "虚拟门店标记（缺省 0）", example = "0")
	public Integer distributor_self;

	@Schema(description = "区域授权 ID（null/0 → 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "是否营业（字符串，缺省「false」）", example = "false")
	public String is_open;

	@Schema(description = "佣金比例（格式化字符串：rate/100 保留 2 位；0/null → 空串）", example = "0.05")
	public String rate;

	@Schema(description = "是否达达（0/1 Integer）", example = "0")
	public Integer is_dada;

	@Schema(description = "营业状态（Integer，可 null）", nullable = true)
	public Integer business;

	@Schema(description = "达达门店创建（Boolean）", example = "false")
	public Boolean dada_shop_create;

	@Schema(description = "闪送门店创建（Boolean）", example = "false")
	public Boolean shansong_shop_create;

	@Schema(description = "闪送门店 ID", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "店铺介绍", nullable = true)
	public String introduce;

	@Schema(description = "商户 ID（缺省 0）", example = "0")
	public Long merchant_id;

	@Schema(description = "商户名称（缺省空串）", example = "")
	public String merchant_name;

	@Schema(description = "分销类型（缺省 0）", example = "0")
	public Integer distribution_type;

	@Schema(description = "是否需要街道（Boolean）", example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "是否需要楼栋（Boolean）", example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离（缺省 0）", example = "0")
	public Integer delivery_distance;

	@Schema(description = "线下售后（缺省 0）", example = "0")
	public Integer offline_aftersales;

	@Schema(description = "线下售后自营（缺省 0）", example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后店铺 ID（字符串）", nullable = true)
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后其他（缺省 0）", example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "是否自配送（Boolean）", example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "运费时效（缺省 2）", example = "2")
	public Integer freight_time;

	@Schema(description = "是否退运费（缺省 0）", example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通店铺编号", nullable = true)
	public String wdt_shop_no;

	@Schema(description = "旺店通店铺 ID（缺省 0）", example = "0")
	public Long wdt_shop_id;

	@Schema(description = "聚水潭店铺 ID（缺省 0）", example = "0")
	public Long jst_shop_id;

	@Schema(description = "快阵门店 ID（缺省 0）", example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "开启分账（Boolean）", example = "false")
	public Boolean open_divided;

	@Schema(description = "收款主体（0 平台/1 店铺，缺省 0）", example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类 ID（null → 0）", example = "0")
	public Long distributor_category_id;

	@Schema(description = "审核状态（Boolean）", example = "false")
	public Boolean review_status;

	@Schema(description = "经销商 ID（缺省 0）", example = "0")
	public Integer dealer_id;

	@Schema(description = "分账信息（字符串，可 null）", nullable = true)
	public String split_ledger_info;

	@Schema(description = "bspay 分账信息（字符串，可 null）", nullable = true)
	public String bspay_split_ledger_info;

	@Schema(description = "来源（缺省 1）", example = "1")
	public Integer source_from;

	@Schema(description = "开启业务员（Boolean）", example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "展示业务员（缺省 1）", example = "1")
	public Integer show_salesperson;

	@Schema(description = "固定业务员二维码 URL", nullable = true)
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "门店完整地址（格式化拼接；直辖市省略市）", example = "上海市浦东新区世纪大道100号")
	public String store_address;

	@Schema(description = "门店名称（= name）", example = "张三店铺")
	public String store_name;

	@Schema(description = "门店电话（= mobile）", example = "13800000000")
	public String phone;

	@Schema(description = "距离展示（缺省空串）", example = "")
	public String distance_show;

	@Schema(description = "距离单位（缺省空串）", example = "")
	public String distance_unit;

	@Schema(description = "自配送配置（Redis 读取，缺省默认结构；详见 DistributionSelfDeliveryRule）")
	public DistributionFrontStoreRowDoc.DistributionSelfDeliveryRuleDoc selfDeliveryRule;


	@Schema(description = "距离（公里字符串；仅 lng/lat 均传非 0 且解析成功时出现）", example = "1.25")
	public String distance;

	@Schema(description = "name 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object name_lang;

	@Schema(description = "contact 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object contact_lang;

	@Schema(description = "logo 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object logo_lang;

	@Schema(description = "province 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object province_lang;

	@Schema(description = "city 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object city_lang;

	@Schema(description = "area 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object area_lang;

	@Schema(description = "address 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object address_lang;

	@Schema(description = "introduce 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object introduce_lang;

	@Schema(description = "白名单行 id（仅 show_type=self 且无请求坐标时出现，白名单 created DESC 排序键）", example = "5")
	public Long sort_id;

	@Schema(description = "店铺分类名称（按 distributor_category_id 回填，找不到空串）", example = "餐饮")
	public String distributor_category_name;

	@Schema(description = "店铺标签关联数组（仅 show_tag!=0；13 键行，同 DistributionAdminListTagRow）")
	@ArraySchema(schema = @Schema(implementation = cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc.DistributionAdminListTagRowDoc.class))
	public List<Object> tagList;

	@Schema(description = "进行中店铺卡券数组（仅 show_discount!=0；16 列行）")
	@ArraySchema(schema = @Schema(implementation = DistributionShopListCardRowDoc.class))
	public List<Object> discountCardList;

	@Schema(description = "进行中营销活动数组（仅 show_marketing_activity!=0；13 列行）")
	@ArraySchema(schema = @Schema(implementation = DistributionIsValidMarketingRowDoc.class))
	public List<Object> marketingActivityList;

	@Schema(description = "净销量（仅 show_sales_count!=0；Integer）", example = "120")
	public Integer sales_count;

	@Schema(description = "评分（仅 show_score!=0；avg_star/default）")
	public DistributionIsValidScoreDoc scoreList;

	@Schema(description = "商品数组（仅 show_items!=0；每店最多 10 条，7 键行）")
	@ArraySchema(schema = @Schema(implementation = DistributionShopListItemRowDoc.class))
	public List<Object> itemList;
}
