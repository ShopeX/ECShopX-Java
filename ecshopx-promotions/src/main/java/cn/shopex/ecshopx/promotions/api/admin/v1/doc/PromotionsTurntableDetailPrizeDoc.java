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
 * 仅 OpenAPI 文档；大转盘详情奖项元素（DB prize_data 归一存储键 TurntableAdminSaveRules.normalize:85-125
 * + getPrizeInfo 条件 prize_detail）。历史数据可能含其他透传键。
 * type=coupon → prize_detail=卡券模板行（DiscountCardListRow 基础 72 键，查无 []）；
 * type=coupons → prize_detail=券包行（PromotionsTurntableDetailPackageRow 恒 9 键，查无 []）；其他类型无 prize_detail。
 */
@Schema(name = "PromotionsTurntableDetailPrize")
public class PromotionsTurntableDetailPrizeDoc {

	@Schema(description = "奖项 ID（32 位无连字符 UUID）", example = "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6")
	public String prize_id;

	@Schema(description = "排序（缺省序号）", example = "1")
	public Integer sort;

	@Schema(description = "奖项名（缺省「奖项」）", example = "满100减10券")
	public String name;

	@Schema(description = "奖项类型（coupon/coupons/point/thanks 等，小写）", example = "coupon")
	public String type;

	@Schema(description = "奖项值（coupon=卡券 ID / coupons=券包 ID / point=积分数）", example = "10")
	public Object value;

	@Schema(description = "中奖概率（缺省 0）", example = "10")
	public Integer probability;

	@Schema(description = "【条件键】每日库存", example = "")
	public Object dailyStock;

	@Schema(description = "【条件键】背景色", example = "")
	public Object backgroundColor;

	@Schema(description = "【条件键】奖项图", example = "")
	public Object image;

	@Schema(description = "旧键镜像（=type）", example = "coupon")
	public String prize_type;

	@Schema(description = "旧键镜像（=probability）", example = "10")
	public Integer prize_probability;

	@Schema(description = "旧键镜像（=value）", example = "10")
	public Object prize_value;

	@Schema(description = "【条件键：有 dailyStock】旧键镜像（=dailyStock）", example = "")
	public Object stock;

	@Schema(description = "【条件键：coupon/coupons】卡券模板行（DiscountCardListRow 基础键）或券包行（PromotionsTurntableDetailPackageRow）；查无 []", example = "")
	public Object prize_detail;

}
