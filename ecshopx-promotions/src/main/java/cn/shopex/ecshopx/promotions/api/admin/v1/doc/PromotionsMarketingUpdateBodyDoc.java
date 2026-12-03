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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改满减满折请求体（MarketingActivityController.updateMarketingActivity，@FlexibleBody Map **required=true**，
 * 空 body → FlexibleBody 解析器 422「请求体不能为空」）。
 * **双通道 mergeInput：query 参数先取首个非空白值，body 同名键覆盖 query**（与 goods rebateConf 同语义）。
 * company_id/operator_type/source_id/source_type 由 JWT 强制覆盖（请求同名键无效）。
 * 8 个键支持 JSON 字符串自动解析（condition_value/shop_ids/item_ids/item_category/tag_ids/brand_ids/gifts/valid_grade），
 * 非法 JSON → 422「{key} 格式错误」（condition_value 为「活动规则格式错误」）。
 * 校验链：use_bound 归一（**update 互斥清空：1/2 清 tag_ids+brand_ids、3 清 brand_ids、4 清 tag_ids**）→ marketing_id 必填正整数 → 8 必填 → plus_price_buy 皮肤 → 时间解析 → 类型/条件枚举 → 商品/店铺/时段 →
 * 分类型规则（递增/区间）→ 跨促销冲突 guard → 活动存在性（查无 422「编辑的活动不存在」）→ **已结束（now>end_time）422「活动已结束，不允许修改」**。
 */
@Schema(name = "PromotionsMarketingUpdateBody")
public class PromotionsMarketingUpdateBodyDoc {

	@Schema(description = "活动名称（**必填非空白**，否则 422「活动名称必填」）", example = "双12满减")
	public String marketing_name;

	@Schema(description = "活动类型（**必填**，枚举 8 值；缺失 422「活动类型有误」，非枚举 422 同文案）", example = "full_minus")
	public String marketing_type;

	@Schema(description = "活动详细描述（**必填非空白**，否则 422「活动详细描述必填」）", example = "满100减10")
	public String marketing_desc;

	@Schema(description = "活动开始时间（**必填**；Unix 秒或日期表达式，Asia/Shanghai 解析；缺失 422「活动开始时间必填」，非法 422「活动开始时间格式错误」）", example = "2026-12-10 00:00:00")
	public Object start_time;

	@Schema(description = "活动结束时间（**必填**；须 > start_time，否则 422「活动结束时间不能小于开始时间！」）", example = "2026-12-13 00:00:00")
	public Object end_time;

	@Schema(description = "规则条件类型（**必填**；totalfee 按金额 / quantity 按件数；其他值 422「活动规则条件类型有误」）", example = "totalfee")
	public String condition_type;

	@Schema(description = "活动规则（**必填非空**；对象数组或等价 JSON 字符串——字符串非法 JSON → 422「活动规则格式错误」；full_discount 元素{full,discount}、full_minus{full,minus}、plus_price_buy{full,price}、self_select 首元素{full,num}；full_gift/single_gift 由 gifts.filter_full 生成；递增/区间校验见 description）", example = "[{\"full\":\"100\",\"minus\":\"10\"}]")
	public Object condition_value;

	@Schema(description = "适用范围（all/0、goods/1、category/2、tag/3、brand/4；归一后非 0-4 → 422「use_bound 非法」；2/3/4 须对应集合非空；**update 互斥清空：1/2 清 tag_ids+brand_ids、3 清 brand_ids、4 清 tag_ids**）", example = "1")
	public Object use_bound;

	@Schema(description = "指定商品 ID 数组（或 JSON 字符串；use_bound=1 必填非空「活动商品必填」；含赠品 SKU → 422「存在赠品，请检查后再次提交」；member_preference 同商品同时段唯一）", example = "[101]")
	public Object item_ids;

	@Schema(description = "主分类 ID 数组（或 JSON 字符串；use_bound=2 必填；写入活动分类关联表）", example = "[1]")
	public Object item_category;

	@Schema(description = "商品标签 ID 数组（或 JSON 字符串/单值；use_bound=3 必填；非法元素 422「tag_ids 格式错误」）", example = "[1]")
	public Object tag_ids;

	@Schema(description = "品牌 ID 数组（或 JSON 字符串/单值；use_bound=4 必填；非法元素 422「brand_ids 格式错误」）", example = "[1]")
	public Object brand_ids;

	@Schema(description = "适用店铺（0 全场 / 1 指定店铺；缺省 0；=1 时 shop_ids 须非空「活动店铺必填」）", example = "0")
	public Object use_shop;

	@Schema(description = "店铺 ID 数组（或 JSON 字符串；非 distributor 且缺失/null/空数组 → 缺省 [0]；distributor 操作员强制 [distributor_id]）", example = "[0]")
	public Object shop_ids;

	@Schema(description = "店铺 ID（仅 operator_type=distributor 时读取：请求值优先，JWT distributor_id 兜底；非数字/负数 → 422「distributor_id 格式错误」）", example = "1")
	public Object distributor_id;

	@Schema(description = "赠品数组（full_gift/single_gift/plus_price_buy 必填非空「赠品不能为空」；元素键 item_id 必填（SKU 查无 422「商品不存在」）、filter_full 门槛（totalfee≥0.01/quantity≥1）、price 元（plus_price_buy 校验 SKU 价≥加价「赠品金额不能低于加价购金额」）、store 缺省 0、gift_num 缺省 1）", example = "[{\"item_id\":201,\"filter_full\":100,\"gift_num\":1}]")
	public Object gifts;

	@Schema(description = "会员等级 ID 数组（或 JSON 字符串；member_preference 必填非空「请至少选择一个会员等级」）", example = "[1]")
	public Object valid_grade;

	@Schema(description = "会员人群标签 ID 数组（仅 full_minus/full_discount/full_gift 生效；非空时校验标签可用，不可用 422；写入 member_tag_ids）", example = "[1]")
	public Object member_tag_ids;

	@Schema(description = "人群标签模式（include 适用 / exclude 不适用；有 member_tag_ids 时缺省 include）", example = "include")
	public String member_tag_mode;

	@Schema(description = "适用平台（0 全场 1 PC 2 小程序 3 H5；缺省 0）", example = "0")
	public Object used_platform;

	@Schema(description = "是否按比例多次赠送（boolean 宽松：非 false/0/空白 → true；缺省不写走 DB 默认 false）", example = "false")
	public Object in_proportion;

	@Schema(description = "是否上不封顶（boolean 宽松同上）", example = "false")
	public Object canjoin_repeat;

	@Schema(description = "参与次数限制（int；缺省 0）", example = "0")
	public Object join_limit;

	@Schema(description = "是否包邮（boolean 宽松同上）", example = "false")
	public Object free_postage;

	@Schema(description = "促销标签（截断至 15 字符存储）", example = "满减")
	public String promotion_tag;

	@Schema(description = "审核状态（非空白才写入）", example = "")
	public String check_status;

	@Schema(description = "审核原因（非空白才写入）", example = "")
	public String reason;

	@Schema(description = "商品类型（非空白才写入；异步标签 Job 用，缺省 normal）", example = "normal")
	public String item_type;

	@Schema(description = "是否加价购标记（boolean 宽松同上）", example = "false")
	public Object is_increase_purchase;

	@Schema(description = "活动广告图 URL（非空白才写入）", example = "")
	public String ad_pic;

	@Schema(description = "导航栏颜色（**plus_price_buy 必填**「请选择导航栏颜色」）", example = "#FF0000")
	public String navbar_color;

	@Schema(description = "活动背景图（**plus_price_buy 必填**「请上传活动背景图」）", example = "")
	public String activity_background;

	@Schema(description = "时间背景颜色（可选非空白才写入）", example = "")
	public String timeBackgroundColor;

	@Schema(description = "关联营销 ID（Number 且 >0 才写入）", example = "0")
	public Object rel_marketing_id;

	@Schema(description = "活动 ID（**必填正整数**；缺失/非数字/≤0 → 422「marketing_id 必填」；查无 422「编辑的活动不存在」；作为冲突校验排除项）", example = "0")
	public Object marketing_id;

	@Schema(description = "多语言标题（写入 item_multi_lang 表 title 字段，缺省空串）", example = "双12满减")
	public String title;

	@Schema(description = "多语言描述（写入 item_multi_lang 表 description 字段，缺省空串）", example = "满100减10")
	public String description;

	@Schema(description = "国家码（RequestCountryCode.resolve 读取，决定多语言表后缀；缺省走配置默认）", example = "CN")
	public String country_code;

}
