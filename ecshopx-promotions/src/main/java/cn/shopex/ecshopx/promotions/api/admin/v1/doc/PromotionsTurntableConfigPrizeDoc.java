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
 * 仅 OpenAPI 文档；大转盘配置 prize_data JSON 字符串内的奖项元素（TurntableAdminSaveRules.normalize 存储形态，非运行时解析）。
 * 与详情端点不同：**不富化 prize_detail、不解析为数组**，原样 JSON 字符串透传。
 */
@Schema(name = "PromotionsTurntableConfigPrize")
public class PromotionsTurntableConfigPrizeDoc {

	@Schema(description = "奖项 ID（32 位无连字符 UUID；复制活动时重生成）", example = "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6")
	public String prize_id;

	@Schema(description = "排序（保存时缺省序号）", example = "1")
	public Integer sort;

	@Schema(description = "奖项名（保存缺省「奖项」）", example = "满100减10券")
	public String name;

	@Schema(description = "奖项类型（coupon/coupons/point/thanks 等，小写）", example = "coupon")
	public String type;

	@Schema(description = "奖项值（coupon=卡券 ID / coupons=券包 ID / point=积分数；原样存储）", example = "10")
	public Object value;

	@Schema(description = "中奖概率（保存缺省 0）", example = "10")
	public Integer probability;

	@Schema(description = "【条件键】每日库存（传 dailyStock/daily_stock/stock 之一才写入）", example = "100")
	public Object dailyStock;

	@Schema(description = "【条件键】背景色", example = "#FFEECC")
	public Object backgroundColor;

	@Schema(description = "【条件键】奖项图", example = "https://cdn.example.com/prize.png")
	public Object image;

	@Schema(description = "旧键镜像（=type）", example = "coupon")
	public String prize_type;

	@Schema(description = "旧键镜像（=probability）", example = "10")
	public Integer prize_probability;

	@Schema(description = "旧键镜像（=value）", example = "10")
	public Object prize_value;

	@Schema(description = "【条件键：有 dailyStock】旧键镜像（=dailyStock）", example = "100")
	public Object stock;
}
