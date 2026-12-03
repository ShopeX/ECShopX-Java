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
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员任务详情 rule_config（DB JSON 解析 + MemberTaskRuleConfigDisplayService.enrichForAdminDetail）。
 * 存储键随任务类型（见创建 body rule_config 说明）；**非空 rule 恒附加 3 个回显键** category_list/distributor_list/item_list
 * （按对应 *_ids 正整数解析逐 ID 生成，查无名称 ""；空 rule={} 不附加）。回显键不落库（保存时剔除）。
 */
@Schema(name = "PromotionsMemberTaskRuleConfig")
public class PromotionsMemberTaskRuleConfigDoc {

	@Schema(description = "【存储键·购买类】商品范围（unlimited/items/category）", example = "unlimited")
	public String goods_scope;

	@Schema(description = "【存储键·购买类】是否需要确认收货（bool/数字）", example = "true")
	public Object need_receipt;

	@Schema(description = "【存储键·购买类，可选】消费金额门槛（分，≥0）", example = "10000")
	public Long amount_fen;

	@Schema(description = "【存储键·items/favorite 等，可选】商品 ID 数组（正整数）")
	public List<Long> item_ids;

	@Schema(description = "【存储键·category，可选】类目 ID 数组（正整数）")
	public List<Long> category_ids;

	@Schema(description = "【存储键·可选】店铺 ID 数组（正整数）")
	public List<Long> distributor_ids;

	@Schema(description = "【存储键·分享类】分享封面 URL", example = "https://cdn.example.com/share.jpg")
	public String share_cover;

	@Schema(description = "【存储键·分享类】分享标题", example = "好友首单有礼")
	public String share_title;

	@Schema(description = "【存储键·分享类】分享跳转页", example = "pages/index")
	public String share_jump_page;

	@Schema(description = "【存储键·browse】浏览页面", example = "pages/goodsdetail")
	public String page;

	@Schema(description = "【存储键·browse，可选】停留秒数（≥0）", example = "10")
	public Integer stay_seconds;

	@Schema(description = "【回显键·非空 rule 恒在】类目回显（category_ids 逐 ID；查无名称 \"\"；无 ids []）")
	public List<PromotionsMemberTaskCategoryEchoDoc> category_list;

	@Schema(description = "【回显键·非空 rule 恒在】店铺回显（distributor_ids 逐 ID；查无名称 \"\"；无 ids []）")
	public List<PromotionsMemberTaskDistributorEchoDoc> distributor_list;

	@Schema(description = "【回显键·非空 rule 恒在】SKU 回显（item_ids 逐 ID {item_id,item_name,item_bn}；查无空串；无 ids []）")
	public List<PromotionsMemberTaskItemEchoDoc> item_list;

	@Schema(name = "PromotionsMemberTaskCategoryEcho")
	public static class PromotionsMemberTaskCategoryEchoDoc {

		@Schema(description = "类目 ID", example = "10")
		public Long category_id;

		@Schema(description = "类目名（查无 \"\"）", example = "个护")
		public String category_name;
	}

	@Schema(name = "PromotionsMemberTaskDistributorEcho")
	public static class PromotionsMemberTaskDistributorEchoDoc {

		@Schema(description = "店铺 distributor ID", example = "5")
		public Long distributor_id;

		@Schema(description = "店铺名（查无 \"\"）", example = "旗舰店")
		public String name;
	}

	@Schema(name = "PromotionsMemberTaskItemEcho")
	public static class PromotionsMemberTaskItemEchoDoc {

		@Schema(description = "SKU item ID", example = "101")
		public Long item_id;

		@Schema(description = "商品名（查无 \"\"）", example = "口罩")
		public String item_name;

		@Schema(description = "商品货号（查无 \"\"）", example = "BN1001")
		public String item_bn;
	}
}