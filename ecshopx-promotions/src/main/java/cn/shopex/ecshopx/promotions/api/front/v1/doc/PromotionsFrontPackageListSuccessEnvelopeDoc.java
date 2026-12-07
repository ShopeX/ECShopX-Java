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
 * 仅 OpenAPI 文档；组合商品列表成功信封（标准 ApiResult，promotions front
 * PackagePromotionsController.lists → PackagePromotionFrontPackageListService.lists）。
 *
 * <p>证据：data 恒 **2 键 {total_count, list}**，行恒 **19 键**。
 *
 * <p>**三条「静默空页」路径**（均返回 {@code {total_count:0,list:[]}}，**不报错**）：
 * <ul>
 *   <li>item_id ≤ 0（缺失/空白/非数字/负数）；</li>
 *   <li>按 {@code SELECT goods_id FROM items WHERE item_id=? LIMIT 1} 查无行；</li>
 *   <li>该行 goods_id 为 NULL 或 ≤ 0。</li>
 * </ul>
 * **注意该 SQL 不带 company_id 条件**（跨公司 item 也能解析出 goods_id，随后活动查询才按 company_id 过滤）。
 *
 * <p>活动查询：company_id + goods_id + **package_status='AGREE'** +
 * **start_time &lt; now**（严格小于）+ **end_time &gt; now**（严格大于），**start_time DESC** 分页。
 *
 * <p>**门店回退**：distributor_id &gt; 0 时先按 source_type='distributor' + source_id=该值 查；
 * **本页 list 为空或 total_count=0 时，自动改用 distributorFilter=0 重查**（即回退到不限门店）。
 *
 * <p>因查询已限定进行中，行内 {@code status} **恒 "ongoing"**、{@code package_status} **恒 "AGREE"**。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PromotionsFrontPackageListSuccessEnvelope",
		description = "组合商品列表成功信封（data 恒 2 键；行 19 键；item_id 无效时静默空页）")
public class PromotionsFrontPackageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "组合促销分页（恒 2 键）")
	public PromotionsFrontPackageListDataDoc data;

	@Schema(name = "PromotionsFrontPackageListData")
	public static class PromotionsFrontPackageListDataDoc {

		@Schema(description = "符合条件的组合促销总数（分页 count；item_id 无效或商品解析失败 → 0）", example = "1")
		public Long total_count;

		@Schema(description = "组合促销行（19 键，start_time DESC；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "组合促销行（19 键，start_time DESC；无数据 → []）"),
				schema = @Schema(implementation = PromotionsFrontPackageListRowDoc.class))
		public List<PromotionsFrontPackageListRowDoc> list;
	}

	/** 行 19 键：{@code toListRow}。 */
	@Schema(name = "PromotionsFrontPackageListRow", description = "组合促销行（19 键）")
	public static class PromotionsFrontPackageListRowDoc {

		@Schema(description = "组合促销规则 ID", example = "301")
		public Long package_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "货品 ID（由入参 item_id 经 items.goods_id 解析得到）", example = "2001")
		public Long goods_id;

		@Schema(description = "主商品 SKU ID", example = "1001")
		public Long main_item_id;

		@Schema(description = "主商品价格（**分**）", example = "9900")
		public Long main_item_price;

		@Schema(description = "组合促销名称", example = "双十一组合装")
		public String package_name;

		@Schema(description = "适用会员等级（DB 逗号串 split+trim 后去空；空/空白 → []）", example = "[\"1\",\"2\"]")
		@ArraySchema(
				arraySchema = @Schema(description = "适用会员等级（逗号串拆分；空 → []）"),
				schema = @Schema(type = "string", implementation = String.class, example = "1"))
		public List<String> valid_grade;

		@Schema(
				description = "使用平台（0 全场 / 1 仅 PC / 2 仅 WAP / 3 仅 APP；缺省 0，可 null）",
				example = "0",
				nullable = true)
		public Integer used_platform;

		@Schema(description = "是否包邮（DB boolean，缺省 false，可 null）", example = "false", nullable = true)
		public Boolean free_postage;

		@Schema(description = "组合内各商品总价（**分**，缺省 0，可 null）", example = "19800", nullable = true)
		public Integer package_total_price;

		@Schema(description = "起始时间（Unix 秒；**列表排序键 DESC**）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "截止时间（Unix 秒）", example = "1765555200")
		public Integer end_time;

		@Schema(
				description = "审核状态（**查询已限定 AGREE，本列表恒 AGREE**）",
				example = "AGREE",
				allowableValues = {"AGREE"})
		public String package_status;

		@Schema(description = "审核不通过原因（缺省空串，可 null；本列表恒为审核通过行）", example = "", nullable = true)
		public String reason;

		@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
		public Integer updated;

		@Schema(description = "添加者类型（distributor 表示门店添加；可 null）", example = "distributor", nullable = true)
		public String source_type;

		@Schema(description = "添加者 ID（如门店 ID；**null → 0**）", example = "0")
		public Long source_id;

		@Schema(
				description = "展示状态：start>now → waiting；end<now → end；否则 ongoing。"
						+ "**查询已限定 start<now 且 end>now，故本列表恒 ongoing**",
				example = "ongoing",
				allowableValues = {"waiting", "ongoing", "end"})
		public String status;
	}
}