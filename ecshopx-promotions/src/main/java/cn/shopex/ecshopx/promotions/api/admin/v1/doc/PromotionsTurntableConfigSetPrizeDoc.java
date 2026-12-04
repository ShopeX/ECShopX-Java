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
 * 仅 OpenAPI 文档；大转盘配置保存 prize_data 奖项元素（TurntableAdminSaveRules.normalizeAndAssignPrizeIds + TurntablePrizeDataSchema.validatePrizeList）。
 * 兼容旧键：prize_title→name、prize_type→type、prize_value→value、prize_probability→probability、daily_stock/stock→dailyStock。
 * 校验：name ≤5 字；type 仅 thanks/points/coupon/coupons；probability 0～100 且合计 ≤100；**必须至少一个 thanks**；
 * points 的 value 须 >0；coupon/coupons 的 value 必填且 dailyStock 必填非负（0=今日不可中）。
 */
@Schema(name = "PromotionsTurntableConfigSetPrize")
public class PromotionsTurntableConfigSetPrizeDoc {

	@Schema(description = "奖项 ID（可选；空白时编辑按索引沿用库内旧 ID，否则生成 32 位无连字符 UUID）", example = "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6")
	public String prize_id;

	@Schema(description = "排序（可选整数，缺省序号 i+1）", example = "1")
	public Object sort;

	@Schema(description = "奖项名（**≤5 字**；回退 prize_title，再缺省「奖项」）", example = "满减券")
	public String name;

	@Schema(description = "旧奖项名键（name 空白时回退）", example = "满减券")
	public String prize_title;

	@Schema(description = "奖项类型（**thanks/points/coupon/coupons**，小写归一；回退 prize_type；其他 → 422「奖项[i]: type 非法」）",
			example = "coupon", allowableValues = {"thanks", "points", "coupon", "coupons"})
	public String type;

	@Schema(description = "旧类型键（type 空白时回退）", example = "coupon")
	public String prize_type;

	@Schema(description = "奖项值（points=正整数积分；coupon=卡券 ID / coupons=券包 ID（必填非空）；thanks 可 null；回退 prize_value）", example = "10")
	public Object value;

	@Schema(description = "旧值键（无 value 键时回退）", example = "10")
	public Object prize_value;

	@Schema(description = "中奖概率（整数 0～100，缺省回退 prize_probability 再 0；**全部奖项合计 ≤100**）", example = "10")
	public Object probability;

	@Schema(description = "旧概率键（probability 缺失时回退）", example = "10")
	public Object prize_probability;

	@Schema(description = "每日库存（**coupon/coupons 必填非负整数**；0=今日不可中；回退 daily_stock/stock；存储时同步镜像 stock 键）", example = "100")
	public Object dailyStock;

	@Schema(description = "旧每日库存键（dailyStock 缺失时回退）", example = "100")
	public Object daily_stock;

	@Schema(description = "旧每日库存键（dailyStock/daily_stock 缺失时回退）", example = "100")
	public Object stock;

	@Schema(description = "背景色（可选，原样存储）", example = "#FFEECC")
	public Object backgroundColor;

	@Schema(description = "奖项图（可选，原样存储）", example = "https://cdn.example.com/prize.png")
	public Object image;
}
