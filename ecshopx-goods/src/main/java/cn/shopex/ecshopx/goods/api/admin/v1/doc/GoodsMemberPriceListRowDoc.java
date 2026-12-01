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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；会员价列表行（allOf 管理端列表行 GoodsItemsAdminListRow + 会员价专属键）。
 * 证据：{@code GoodsItemsListFacadeService.buildAdminPlatformSkuListForMemberPrice}——
 * toRow 标准行 + default_item_id 归一（缺省/null/0/非数字 → item_id）+ {@code DistributorItemsListSkuSpecApplier.apply}
 * （item_spec/item_spec_desc）+ type_labels + 多语言 + enrichAll + 药品条件键；
 * {@code MemberPriceListQueryService.getMemberPriceList} 逐行附 memberGrade（{@code buildMemberGradeTemplate}：
 * vipGrade/grade 两桶，键为等级 ID 字符串；cell 固定键 vip_grade_id/grade_name[/lv_type]/mprice，mprice 缺省 ""，
 * 由 items_member_price.mprice JSON（grade/vipGrade 桶）经 {@code applyMpriceIntoTemplate} 回填）。
 */
@Schema(name = "GoodsMemberPriceListRow", allOf = {GoodsItemsAdminListRowDoc.class})
public class GoodsMemberPriceListRowDoc {

	@Schema(description = "规格列表（item_spec 属性关系组装，键见 GoodsMemberPriceSpec；无规格 []）")
	public List<GoodsMemberPriceSpecDoc> item_spec;

	@Schema(description = "规格描述（spec_name:spec_value_name 逗号拼接；无规格 \"\"）", example = "颜色:白色,尺码:XL")
	public String item_spec_desc;

	@Schema(description = "会员价等级模板（vipGrade/grade 两桶；动态键为等级 ID 字符串；mprice 缺省 \"\"，已配置会员价回填）")
	public GoodsMemberPriceGradeDoc memberGrade;

	@Schema(name = "GoodsMemberPriceSpec", description = "会员价列表规格项（item_spec 属性关系；自定义值名优先）")
	public static class GoodsMemberPriceSpecDoc {

		@Schema(description = "商品 ID", example = "101")
		public Long item_id;

		@Schema(description = "规格属性 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "2")
		public Long spec_value_id;

		@Schema(description = "规格名（属性缺失 \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（无自定义 null）", nullable = true)
		public String spec_custom_value_name;

		@Schema(description = "规格值名（自定义优先，否则属性值；缺失 \"\"）", example = "白色")
		public String spec_value_name;

		@Schema(description = "商品规格图 URL 列表（无 []）")
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（商品图优先，否则属性值图；无 \"\"）", example = "")
		public String spec_image_url;
	}

	@Schema(name = "GoodsMemberPriceGrade", description = "会员价等级模板（vipGrade VIP 等级 / grade 会员卡等级；键为等级 ID 字符串）")
	public static class GoodsMemberPriceGradeDoc {

		@Schema(
				description = "VIP 等级桶（动态键：vip_grade_id 字符串 → cell；来自 vip_grade 启用列表）",
				example = "{\"1\":{\"vip_grade_id\":1,\"grade_name\":\"VIP1\",\"lv_type\":1,\"mprice\":\"9000\"}}")
		public Map<String, GoodsMemberPriceVipGradeCellDoc> vipGrade;

		@Schema(
				description = "会员卡等级桶（动态键：grade_id 字符串 → cell；来自 member_card_grade 列表）",
				example = "{\"2\":{\"vip_grade_id\":2,\"grade_name\":\"银卡\",\"mprice\":\"8500\"}}")
		public Map<String, GoodsMemberPriceGradeCellDoc> grade;
	}

	@Schema(name = "GoodsMemberPriceVipGradeCell", description = "VIP 等级会员价 cell")
	public static class GoodsMemberPriceVipGradeCellDoc {

		@Schema(description = "VIP 等级 ID", example = "1")
		public Object vip_grade_id;

		@Schema(description = "等级名", example = "VIP1")
		public String grade_name;

		@Schema(description = "等级类型（vip_grade.lv_type 原值）", example = "1")
		public Object lv_type;

		@Schema(description = "会员价（缺省 \"\"；已配置回填 mprice JSON 值，单位分）", example = "9000")
		public Object mprice;
	}

	@Schema(name = "GoodsMemberPriceGradeCell", description = "会员卡等级会员价 cell")
	public static class GoodsMemberPriceGradeCellDoc {

		@Schema(description = "会员卡等级 ID（键名 vip_grade_id，值 grade_id）", example = "2")
		public Object vip_grade_id;

		@Schema(description = "等级名", example = "银卡")
		public String grade_name;

		@Schema(description = "会员价（缺省 \"\"；已配置回填 mprice JSON 值，单位分）", example = "8500")
		public Object mprice;
	}
}