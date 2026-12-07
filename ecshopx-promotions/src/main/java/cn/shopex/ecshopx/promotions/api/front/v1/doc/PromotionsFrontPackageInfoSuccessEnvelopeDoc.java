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
 * 仅 OpenAPI 文档；组合商品详情成功信封（标准 ApiResult，promotions front
 * PackagePromotionsController.info → PackagePromotionFrontPackageInfoService.info）。
 *
 * <p>证据：data 恒 **22 键** = 活动 18 键 + {@code mainItem} + {@code main_package_price}
 * + {@code package_price} + {@code itemLists}。
 *
 * <p>**与列表不同：详情不过滤 package_status / 时间窗**，任何状态（含未审核/已取消/已结束）
 * 只要 (package_id, company_id) 命中就返回；查无 → 嵌入 422「未查到相关组合商品」。
 *
 * <p>{@code mainItem}：主 SKU 关联行（**main_item_id ASC，LIMIT 1000**）经 SKU 列表加载后按
 * default_item_id 分组，取**第一组**的根 item_id 调商品详情；无可用主 SKU → **{}**。
 * 随后覆写 {@code price}=各主 SKU 售价最小值、{@code package_price}=各主 SKU 组合价最小值。
 *
 * <p>{@code itemLists}：子商品关联行（**created DESC，LIMIT 1000**）同样分组，**每组一个商品详情对象**；
 * 按 default_item_id 聚合后覆写 price / package_price 最小值。**没有可用子商品时为 []**。
 *
 * <p>**两个价格映射的键是 item_id 字符串**（动态键）：
 * <ul>
 *   <li>{@code main_package_price}：{market_price=SKU 售价, price=主商品组合价}，**仅收录 SKU 加载成功的项**；</li>
 *   <li>{@code package_price}：{market_price=关联行 price, price=关联行 package_price}，
 *       **market_price 对每个非空 item_id 都写入（即使 SKU 加载失败），price 仅 SKU 命中时写入**。</li>
 * </ul>
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PromotionsFrontPackageInfoSuccessEnvelope",
		description = "组合商品详情成功信封（data 恒 22 键；不过滤活动状态与时间窗）")
public class PromotionsFrontPackageInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "组合商品详情（恒 22 键）")
	public PromotionsFrontPackageInfoDataDoc data;

	@Schema(name = "PromotionsFrontPackageInfoData", description = "组合商品详情（22 键）")
	public static class PromotionsFrontPackageInfoDataDoc {

		@Schema(description = "组合促销规则 ID", example = "301")
		public Long package_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "货品 ID", example = "2001")
		public Long goods_id;

		@Schema(description = "主商品 SKU ID", example = "1001")
		public Long main_item_id;

		@Schema(description = "主商品价格（**分**；**详情 null → 0，且为 Integer**，列表为 Long 原值）", example = "9900")
		public Integer main_item_price;

		@Schema(description = "组合促销名称", example = "双十一组合装")
		public String package_name;

		@Schema(description = "适用会员等级（逗号串 split+trim 去空；空 → []）", example = "[\"1\",\"2\"]")
		@ArraySchema(
				arraySchema = @Schema(description = "适用会员等级（空 → []）"),
				schema = @Schema(type = "string", implementation = String.class, example = "1"))
		public List<String> valid_grade;

		@Schema(description = "使用平台（0 全场 / 1 仅 PC / 2 仅 WAP / 3 仅 APP；缺省 0，可 null）", example = "0", nullable = true)
		public Integer used_platform;

		@Schema(description = "是否包邮（缺省 false，可 null）", example = "false", nullable = true)
		public Boolean free_postage;

		@Schema(description = "组合内各商品总价（**分**，缺省 0，可 null）", example = "19800", nullable = true)
		public Integer package_total_price;

		@Schema(description = "起始时间（Unix 秒）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "截止时间（Unix 秒）", example = "1765555200")
		public Integer end_time;

		@Schema(
				description = "审核状态（**详情不过滤**：NO_REVIEWED 未审核 / PENDING 待审核 / AGREE 通过 / REFUSE 拒绝 / CANCEL 取消）",
				example = "AGREE",
				allowableValues = {"NO_REVIEWED", "PENDING", "AGREE", "REFUSE", "CANCEL"})
		public String package_status;

		@Schema(description = "审核不通过原因（缺省空串，可 null）", example = "", nullable = true)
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
				description =
						"主商品详情对象（**无可用主 SKU 或商品查无 → {}**）；"
								+ "price 覆写为各主 SKU 售价最小值，package_price 覆写为组合价最小值")
		public PromotionsFrontPackageItemDetailDoc mainItem;

		@Schema(
				description =
						"主商品价格映射（**动态键 = 主 SKU item_id 字符串**，值为 {market_price, price}；"
								+ "**仅收录 SKU 加载成功的项**；无 → {}）",
				example = "{\"1001\":{\"market_price\":9900,\"price\":8800}}")
		public Object main_package_price;

		@Schema(
				description =
						"子商品价格映射（**动态键 = 子 SKU item_id 字符串**）。"
								+ "**market_price 对每个非空 item_id 都写入（即使 SKU 加载失败），"
								+ "price 仅在 SKU 命中时写入** —— 故值可能只有 market_price 一键；无 → {}",
				example = "{\"1002\":{\"market_price\":5900,\"price\":4900},\"1003\":{\"market_price\":3900}}")
		public Object package_price;

		@Schema(description = "子商品详情对象数组（按 default_item_id 分组，created DESC；无可用子商品 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "子商品详情对象（无 → []）"),
				schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.class))
		public List<PromotionsFrontPackageItemDetailDoc> itemLists;
	}
}