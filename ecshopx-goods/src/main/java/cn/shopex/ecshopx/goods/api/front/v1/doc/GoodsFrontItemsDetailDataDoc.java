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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；wxapp 商品详情 data（allOf GoodsItemsDetailRow〔含基础 GoodsItemsListRow〕+ 前台覆盖/条件键）。
 * **is_total_store 主行与 spec 行均被剔除**（stripIsTotalStore）；store/sales 以 item_total_store/item_total_sales 对齐。
 * 活动分支：spec 行仅保留活动 SKU 按 act_price 升序，首行键覆写主行；normal：会员价（含动态 {lv_type}_price 键）+promotion_activity+promoter_price+cur。
 * 后置 16-28：memberpreference_activity（marketing_desc/marketing_name/user_grade_valid Boolean/status + 条件 member_grade 名称数组）、kaquan_list（卡券行=DiscountCardsRowMapperService 72 基础键〔同 DiscountCardListRow 基础，含 abstract〕+tag_ids/brand_ids/get_num/use_num/time_limit/date_status）、no_post、limited_buy 等级命中、store·sales 对齐、拼团 min、三 Redis 开关、TDK、药品、spec custom_spec_id/name、itemName、design_works。
 * 物流富化（非 preview）+ standard 云店可售合并（非大屏/非活动跳过/非供应商）。
 */
@Schema(name = "GoodsFrontItemsDetailData", allOf = {GoodsItemsDetailRowDoc.class})
public class GoodsFrontItemsDetailDataDoc {

	@Schema(description = "活动类型（normal/limited_time_sale/seckill/group；limited_buy 命中才输出）", example = "normal")
	public String activity_type;

	@Schema(description = "活动 info（活动分支恒在；limited_buy 命中等级=info 原样）", example = "{\"item_total_store\":50}")
	public java.util.Map<String, Object> activity_info;

	@Schema(description = "活动价（分；活动分支 replaceItemInfo）", example = "8800")
	public Long act_price;

	@Schema(description = "活动限购（活动分支）", example = "2")
	public Integer limit_num;

	@Schema(description = "活动已售（活动分支；null → 0）", example = "0")
	public Object sales_store;

	@Schema(description = "秒杀 id（**仅 limited_time_sale/seckill**）", example = "9")
	public Long seckill_id;

	@Schema(description = "拼团队伍（**仅 group**；rig_up 才非空，否则 []）")
	public java.util.List<Object> groups_list;

	@Schema(description = "会员价（分；normal 分支登录会员）", example = "9000")
	public Long member_price;

	@Schema(description = "会员等级名（normal 分支；spec 行被移除）", example = "VIP1")
	public String member_grade_name;

	@Schema(description = "推广佣金（分；normal 按配置计算；活动分支恒 0）", example = "0")
	public Long promoter_price;

	@Schema(description = "默认货币（normal；5 键+条件 use_platform；rate Double 原样）", example = "{\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true}")
	public java.util.Map<String, Object> cur;

	@Schema(description = "会员优选（**条件**：首条；4 键+条件 member_grade，见 javadoc）", example = "{\"marketing_name\":\"会员优选\",\"user_grade_valid\":true,\"status\":2}")
	public java.util.Map<String, Object> memberpreference_activity;

	@Schema(description = "可领卡券（恒在；total_count/pagers.total 字符串+list，见 javadoc）", example = "{\"total_count\":\"0\",\"pagers\":{\"total\":\"0\"},\"list\":[]}")
	public java.util.Map<String, Object> kaquan_list;

	@Schema(description = "不配送区域（恒在；模板 nopost_conf JSON 解码；无 → []）")
	public Object no_post;

	@Schema(description = "汇率展示开关（Redis；缺省 false）", example = "false")
	public Boolean rate_status;

	@Schema(description = "销量展示开关（Redis；缺省 true）", example = "true")
	public Boolean sales_setting;

	@Schema(description = "库存展示开关（Redis；缺省 true）", example = "true")
	public Boolean store_setting;

	@Schema(description = "TDK（**仅 is_tdk=1**：details 切片+tdk_content 覆写三键）", example = "{\"title\":\"\",\"mate_description\":\"\",\"mate_keywords\":\"\"}")
	public java.util.Map<String, Object> tdk_data;

	@Schema(description = "商品名驼峰镜像（恒在=item_name）", example = "口罩")
	public String itemName;

	@Schema(description = "商品前台标签列表（仅 front_show=1，兼容子 SKU 合并 default_item_id 标签，按 sort DESC、created DESC 排序并按请求语种覆盖；无标签为 []）")
	public java.util.List<GoodsFrontSelectTagRowDoc> tagList;

	@Schema(description = "酷家乐设计关联（恒在；6 键行；port 缺失/异常 → []）")
	public java.util.List<GoodsFrontDesignWorkRowDoc> design_works;

	@Schema(description = "药品信息（条件：is_medicine=1 有药品行；22 键同列表）", example = "{\"max_num\":2,\"is_prescription\":0}")
	public java.util.Map<String, Object> medicine_data;

	@Schema(description = "药品规格（条件：药品且 nospec 真值）", example = "10mg")
	public String medicine_spec;

	@Schema(
			description =
					"商品详情广告（恒在，可多条；已发布+有效期内+全部商品或当前SPU/SKU命中；sort DESC、id DESC；前端按 position 分组：naverpay_top/buy_button_top）",
			example = "[{\"id\":1001,\"name\":\"Naverpay优惠\",\"position\":\"naverpay_top\",\"image_url\":\"https://cdn.example.com/ad.jpg\",\"link\":\"\",\"sort\":2}]")
	public java.util.List<java.util.Map<String, Object>> detail_ads;
}
