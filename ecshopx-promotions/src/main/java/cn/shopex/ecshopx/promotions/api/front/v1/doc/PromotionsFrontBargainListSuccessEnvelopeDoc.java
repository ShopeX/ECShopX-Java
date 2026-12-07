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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；砍价列表成功信封（标准 ApiResult，promotions front
 * BargainPromotionsController.getBargainList → BargainPromotionsListService.getBargainList(long,int,int,String)）。
 *
 * <p>证据：data 恒 2 键 {total_count,list}。查询 {@code countBargainListActiveForFront} /
 * {@code selectBargainListPageActiveForFront}：company_id + **begin_time ≤ now < end_time**（仅进行中活动），
 * created DESC，LIMIT offset,pageSize。total_count 为 0 时 list 恒 []。
 *
 * <p>行 23 键（{@code BargainPromotionCreateService.toBargainListRow}）；随后
 * {@code BargainPromotionMultiLangReadService.applyTitleAndAdPic} 按请求语言从
 * {@code outside_item_multi_lang_mod_lang_{suffix}} 覆盖 **title / ad_pic**（命中才覆盖）。
 *
 * <p>**本列表只返回进行中活动，故 is_expired 恒 false**（该键仍返回）。副作用：无（只读 SELECT）。
 */
@Schema(name = "PromotionsFrontBargainListSuccessEnvelope")
public class PromotionsFrontBargainListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "砍价活动分页（恒 2 键）")
	public PromotionsFrontBargainListDataDoc data;

	@Schema(name = "PromotionsFrontBargainListData")
	public static class PromotionsFrontBargainListDataDoc {

		@Schema(description = "进行中活动全量计数（分页前）", example = "2")
		public Integer total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "砍价活动行（23 键，created DESC；无数据 → []）"),
				schema = @Schema(implementation = PromotionsFrontBargainListRowDoc.class))
		public List<PromotionsFrontBargainListRowDoc> list;
	}

	/** 行 23 键。证据：{@code toBargainListRow}。 */
	@Schema(name = "PromotionsFrontBargainListRow", description = "砍价活动行（23 键）")
	public static class PromotionsFrontBargainListRowDoc {

		@Schema(description = "砍价活动 ID", example = "12")
		public Long bargain_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "活动名称（**按请求语言多语言覆盖**，命中才覆盖）", example = "双十一砍价")
		public String title;

		@Schema(description = "广告图（**按请求语言多语言覆盖**）", example = "https://cdn.example.com/ad.jpg")
		public String ad_pic;

		@Schema(description = "商品名称", example = "示例商品")
		public String item_name;

		@Schema(description = "商品图片（**DB 字符串列原样**，非数组）", example = "https://cdn.example.com/item.jpg")
		public String item_pics;

		@Schema(description = "商品详情（可 null）", example = "商品介绍")
		public String item_intro;

		@Schema(description = "市场价（**分**）", example = "19900")
		public Integer mkt_price;

		@Schema(description = "购买价（**分**）", example = "9900")
		public Integer price;

		@Schema(description = "购买限制数量", example = "1")
		public Integer limit_num;

		@Schema(description = "已购买数量（缺省 0）", example = "0")
		public Integer order_num;

		@Schema(description = "砍价规则文案（DB cutdown_rules 列，可 null）", example = "邀请好友助力砍价")
		public String bargain_rules;

		@Schema(
				description =
						"砍价金额区间（DB cutdown_range JSON 解析：数组→数组，非空对象→对象，"
								+ "空/null/非法 JSON → **[]**）。**创建/更新接口不写该列（恒 null），故实际通常为 []**；"
								+ "列注释语义为 {min,max}（单位分）",
				example = "[]")
		public Object bargain_range;

		@Schema(description = "助力人数区间（DB people_range JSON Map，写入端恒 {min,max}；空 → null）")
		public PromotionsFrontBargainPeopleRangeDoc people_range;

		@Schema(description = "底价（**分**，缺省 0）", example = "100")
		public Integer min_price;

		@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
		public Long begin_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
		public Long end_time;

		@Schema(description = "分享文案", example = "快来帮我砍价")
		public String share_msg;

		@ArraySchema(
				arraySchema = @Schema(description = "翻牌图片 URL 数组（DB help_pics JSON；空 → []）"),
				schema = @Schema(type = "string", implementation = String.class, example = "https://cdn.example.com/flop1.jpg"))
		public List<String> help_pics;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200")
		public Integer updated;

		@Schema(description = "是否过期（end_time < now）。**本列表只取进行中活动，故恒 false**", example = "false")
		public Boolean is_expired;

		@Schema(description = "商品 ID（**字符串列原样**）", example = "1001")
		public String item_id;
	}

	/** people_range：写入端 {@code Map.of("min", minPeople, "max", maxPeople)}。 */
	@Schema(name = "PromotionsFrontBargainPeopleRange", description = "助力人数区间（min/max，单位：人）")
	public static class PromotionsFrontBargainPeopleRangeDoc {

		@Schema(description = "最少助力人数", example = "2")
		public Integer min;

		@Schema(description = "最多助力人数", example = "5")
		public Integer max;
	}
}