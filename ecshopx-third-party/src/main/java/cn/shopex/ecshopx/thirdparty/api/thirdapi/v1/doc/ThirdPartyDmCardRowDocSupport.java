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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；达摩卡模板同步后返回的标准卡行
 * （kaquan DiscountCardsRowMapperService.snakeCaseMapFrom，创建/更新后**重查数据库**得到）。
 *
 * <p>恒 **72 键**。注意：**begin_time/end_time 与 begin_date/end_date 同值**；
 * **JSON 键 abstract 映射自 cover_abstract 列**；
 * tag_ids/brand_ids/grade_ids/vip_grade_ids **由逗号串拆成数组**（空串 → []）；
 * 其余 JSON/布尔语义列**按库内字符串原样返回**。
 */
public final class ThirdPartyDmCardRowDocSupport {

	private ThirdPartyDmCardRowDocSupport() {}

	@Schema(name = "ThirdPartyDmCardRow", description = "标准卡行（72 键；创建/更新后重查所得）")
	public static class Row {

		@Schema(description = "标准卡 ID（自增回填）")
		public Long card_id;

		@Schema(description = "公司 ID（**取路径 companyId**）")
		public Long company_id;

		@Schema(description = "库列 card_type（原样返回）")
		public String card_type;

		@Schema(description = "库列 brand_name（原样返回）")
		public String brand_name;

		@Schema(description = "库列 logo_url（原样返回）")
		public String logo_url;

		@Schema(description = "库列 title（原样返回）")
		public String title;

		@Schema(description = "库列 color（原样返回）")
		public String color;

		@Schema(description = "库列 notice（原样返回）")
		public String notice;

		@Schema(description = "库列 description（原样返回）")
		public String description;

		@Schema(description = "库列 date_type（原样返回）")
		public String date_type;

		@Schema(description = "库列 begin_date（原样返回）")
		public Integer begin_date;

		@Schema(description = "库列 end_date（原样返回）")
		public Integer end_date;

		@Schema(description = "**与 begin_date 同值**（映射自同一列）")
		public Integer begin_time;

		@Schema(description = "**与 end_date 同值**（映射自同一列）")
		public Integer end_time;

		@Schema(description = "库列 fixed_term（原样返回）")
		public Integer fixed_term;

		@Schema(description = "库列 service_phone（原样返回）")
		public String service_phone;

		@Schema(description = "库列 center_title（原样返回）")
		public String center_title;

		@Schema(description = "库列 center_sub_title（原样返回）")
		public String center_sub_title;

		@Schema(description = "库列 center_url（原样返回）")
		public String center_url;

		@Schema(description = "库列 custom_url_name（原样返回）")
		public String custom_url_name;

		@Schema(description = "库列 custom_url（原样返回）")
		public String custom_url;

		@Schema(description = "库列 custom_url_sub_title（原样返回）")
		public String custom_url_sub_title;

		@Schema(description = "库列 promotion_url_name（原样返回）")
		public String promotion_url_name;

		@Schema(description = "库列 promotion_url（原样返回）")
		public String promotion_url;

		@Schema(description = "库列 promotion_url_sub_title（原样返回）")
		public String promotion_url_sub_title;

		@Schema(description = "库列 get_limit（原样返回）")
		public Integer get_limit;

		@Schema(description = "库列 use_limit（原样返回）")
		public Integer use_limit;

		@Schema(description = "是否可分享（**库内字符串 true/false**）")
		public String can_share;

		@Schema(description = "是否可转赠（**字符串 true/false**）")
		public String can_give_friend;

		@Schema(name = "abstract", description = "封面摘要（映射自 cover_abstract 列；**JSON 键为 abstract**）")
		public String abstract_;

		@Schema(description = "封面图片（**库内 JSON 字符串原样返回**）")
		public String icon_url_list;

		@Schema(description = "图文列表（**库内 JSON 字符串原样返回**）")
		public String text_image_list;

		@Schema(description = "使用时段限制（**库内 JSON 字符串原样返回**）")
		public String time_limit;

		@Schema(description = "赠品信息（**库内 JSON 字符串原样返回**）")
		public String gift;

		@Schema(description = "库列 default_detail（原样返回）")
		public String default_detail;

		@Schema(description = "库列 discount（原样返回）")
		public Integer discount;

		@Schema(description = "库列 least_cost（原样返回）")
		public Integer least_cost;

		@Schema(description = "库列 reduce_cost（原样返回）")
		public Integer reduce_cost;

		@Schema(description = "库列 deal_detail（原样返回）")
		public String deal_detail;

		@Schema(description = "库列 accept_category（原样返回）")
		public String accept_category;

		@Schema(description = "库列 reject_category（原样返回）")
		public String reject_category;

		@Schema(description = "库列 object_use_for（原样返回）")
		public String object_use_for;

		@Schema(description = "是否可与其他优惠同享（**字符串 true/false**）")
		public String can_use_with_other_discount;

		@Schema(description = "库列 use_platform（原样返回）")
		public String use_platform;

		@Schema(description = "库列 quantity（原样返回）")
		public Integer quantity;

		@Schema(description = "是否全门店可用（**字符串 true/false**）")
		public String use_all_shops;

		@Schema(description = "库列 rel_shops_ids（原样返回）")
		public String rel_shops_ids;

		@Schema(description = "库列 use_scenes（原样返回）")
		public String use_scenes;

		@Schema(description = "库列 self_consume_code（原样返回）")
		public Integer self_consume_code;

		@Schema(description = "是否可领取（**字符串 true/false**）")
		public String receive;

		@Schema(description = "门店 ID（**库内逗号串原样返回**，实体默认逗号）")
		public String distributor_id;

		@Schema(description = "库列 created（原样返回）")
		public Integer created;

		@Schema(description = "库列 updated（原样返回）")
		public Integer updated;

		@Schema(description = "库列 most_cost（原样返回）")
		public Integer most_cost;

		@Schema(description = "库列 use_bound（原样返回）")
		public Integer use_bound;

		@Schema(description = "标签 ID 列表（**逗号串拆分为数组**，空串→[]）")
		public List<String> tag_ids;

		@Schema(description = "品牌 ID 列表（**逗号串拆分为数组**，空串→[]）")
		public List<String> brand_ids;

		@Schema(description = "库列 apply_scope（原样返回）")
		public String apply_scope;

		@Schema(description = "库列 card_code（原样返回）")
		public String card_code;

		@Schema(description = "库列 card_rule_code（原样返回）")
		public String card_rule_code;

		@Schema(description = "库列 kq_status（原样返回）")
		public Integer kq_status;

		@Schema(description = "库列 send_begin_time（原样返回）")
		public Integer send_begin_time;

		@Schema(description = "库列 send_end_time（原样返回）")
		public Integer send_end_time;

		@Schema(description = "库列 lock_time（原样返回）")
		public Integer lock_time;

		@Schema(description = "库列 source_type（原样返回）")
		public String source_type;

		@Schema(description = "库列 source_id（原样返回）")
		public Long source_id;

		@Schema(description = "库列 dm_card_id（原样返回）")
		public String dm_card_id;

		@Schema(description = "库列 dm_use_channel（原样返回）")
		public String dm_use_channel;

		@Schema(description = "等级 ID 列表（**逗号串拆分为数组**，空串→[]）")
		public List<String> grade_ids;

		@Schema(description = "会员等级 ID 列表（**逗号串拆分为数组**，空串→[]）")
		public List<String> vip_grade_ids;

		@Schema(description = "库列 coupon_type（原样返回）")
		public String coupon_type;

		@Schema(description = "库列 guide_issue_quantity（原样返回）")
		public Integer guide_issue_quantity;
	}
}
