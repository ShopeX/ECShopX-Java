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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；注册引导营销配置成功信封（标准 ApiResult，promotions front
 * RegisterPromotionsController.getRegisterPromotionsConfig → RegisterPromotionsConfigReadService）。
 *
 * <p>证据：**data 三形态**，由 register_type 决定：
 * <ul>
 *   <li>**register_type=all**：公司无任何配置 → **[]**；否则对象 {general, membercard}，
 *       **缺失的一侧用占位行补齐**（id/company_id/register_type/ad_title/ad_pic 为空串、
 *       is_open="false"、promotions_value=[]，**占位行无 register_jump_path 键**）</li>
 *   <li>**其他类型（缺省 general）**：按 register_type 取 id ASC LIMIT 1；查无 → **[]**；
 *       命中 → 8 键配置行</li>
 * </ul>
 *
 * <p>ad_title/ad_pic 按请求语言从多语言表覆盖（**register_type=distributor 时不覆盖**；
 * all 分支只对真实 DB 行覆盖，占位行不参与）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PromotionsFrontRegisterPromotionsSuccessEnvelope",
		description = "注册引导营销成功信封（data：[] / 8 键配置行 / {general,membercard}）")
public class PromotionsFrontRegisterPromotionsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"结果三形态：① 无配置 → **空数组 []**；② register_type≠all 且命中 → 8 键配置行；"
							+ "③ register_type=all 且有配置 → {general,membercard}（缺失侧为占位行）。"
							+ "完整样例见本操作 200 响应的 examples")
	@io.swagger.v3.oas.annotations.media.ArraySchema(
			arraySchema = @Schema(description = "data 为数组时恒空"),
			schema =
					@Schema(
							oneOf = {
								PromotionsFrontRegisterPromotionRowDoc.class,
								PromotionsFrontRegisterPromotionsAllDoc.class
							}))
	public java.util.List<Object> data;

	/** all 分支：恒 2 键。 */
	@Schema(name = "PromotionsFrontRegisterPromotionsAll", description = "all 分支（恒 general/membercard 2 键）")
	public static class PromotionsFrontRegisterPromotionsAllDoc {

		@Schema(description = "通用注册营销配置（无则占位行）")
		public PromotionsFrontRegisterPromotionRowDoc general;

		@Schema(description = "会员卡注册营销配置（无则占位行）")
		public PromotionsFrontRegisterPromotionRowDoc membercard;
	}

	/**
	 * 配置行：真实 DB 行恒 8 键；**占位行只有 7 键且值多为空串**（无 register_jump_path）。
	 */
	@Schema(
			name = "PromotionsFrontRegisterPromotionRow",
			description =
					"注册营销配置行（真实行 8 键；**占位行 7 键、值多为空串且无 register_jump_path**）")
	public static class PromotionsFrontRegisterPromotionRowDoc {

		@Schema(description = "配置 ID（**占位行为空串**）", example = "5")
		public Object id;

		@Schema(description = "公司 ID（**占位行为空串**）", example = "38")
		public Object company_id;

		@Schema(description = "是否开启（DB 字符串原样；null → 空串；**占位行恒 \"false\"**）", example = "true")
		public String is_open;

		@Schema(description = "注册类型（general/membercard/distributor 等；**占位行为空串**）", example = "general")
		public String register_type;

		@Schema(description = "广告标题（**按请求语言覆盖**，distributor 类型除外；null/占位 → 空串）", example = "新人有礼")
		public String ad_title;

		@Schema(description = "广告图（**按请求语言覆盖**，同上；null/占位 → 空串）", example = "https://cdn.example.com/ad.jpg")
		public String ad_pic;

		@Schema(
				description =
						"营销配置值（DB JSON 解析：非空对象→对象，数组→数组，文本/数字/布尔→字符串，"
								+ "null→空串，空/非法→**[]**）。membercard 类型常见 {items,coupons,membercard}",
				example = "{\"items\":[],\"coupons\":[],\"membercard\":{\"vip_grade_id\":3,\"card_type\":\"custom\",\"day\":30}}")
		public Object promotions_value;

		@Schema(
				description =
						"注册跳转路径（**条件键**：占位行无此键；DB JSON 解析：非空对象→对象，数组→数组，"
								+ "其余/空/非法→**[]**）",
				example = "[]")
		public Object register_jump_path;
	}
}