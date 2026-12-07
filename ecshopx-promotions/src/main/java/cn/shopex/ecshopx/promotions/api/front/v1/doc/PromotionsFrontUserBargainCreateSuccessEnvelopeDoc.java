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
 * 仅 OpenAPI 文档；参与砍价成功信封（标准 ApiResult，promotions front
 * UserBargainsController.createUserBargain → UserBargainCreateUserBargainService.createUserBargain
 * → toUserBargainRow）。
 *
 * <p>证据：data 恒 **14 键**。**幂等**：同 (company_id,user_id,bargain_id) 已有参与记录 →
 * **直接返回既有行**，不重新生成刀数与金额。
 *
 * <p>**PHP 线格式字符串化**（与「砍价详情」GET 的原生类型不同）：
 * company_id / bargain_id / user_id / mkt_price / price / cutprice_num / cutdown_amount /
 * created / updated **全部为字符串**；null 的 id/时间戳 → **空串 ""**，null 金额 → **"0"**；
 * item_name / authorizer_appid / wxa_appid 空白 → ""；**is_ordered 仍为布尔**。
 *
 * <p>{@code cutprice_range} 为**本次随机生成的刀位数组** [{cut,used}]：
 * 刀数 num 在 people_range 的 [min,max] 内随机；总额 = mkt_price - price；
 * 各刀金额随机拆分（**允许负值**，最小值取 -floor(总额/num/2)），used 初始 0。
 *
 * <p>**副作用**：首次参与 INSERT promotions_user_bargains（cutdown_amount=0、is_ordered=false）；
 * 唯一键冲突 → 嵌入 422「bargain_id为{原串}的砍价活动不存在！」。已有记录时无写库。
 */
@Schema(
		name = "PromotionsFrontUserBargainCreateSuccessEnvelope",
		description = "参与砍价成功信封（data 恒 14 键，id/金额/时间戳为字符串；幂等回放既有行）")
public class PromotionsFrontUserBargainCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "参与记录（恒 14 键）")
	public PromotionsFrontUserBargainCreateRowDoc data;

	@Schema(
			name = "PromotionsFrontUserBargainCreateRow",
			description = "参与砍价记录（14 键；除 is_ordered 与 cutprice_range 外均为字符串）")
	public static class PromotionsFrontUserBargainCreateRowDoc {

		@Schema(description = "公司 ID（**字符串**；null → 空串）", example = "38")
		public String company_id;

		@Schema(description = "公众号 appid（取 claims.woa_appid；空白 → 空串）", example = "wx0987654321fedcba")
		public String authorizer_appid;

		@Schema(description = "小程序 appid（取 claims.wxapp_appid；空白 → 空串）", example = "wx1234567890abcdef")
		public String wxa_appid;

		@Schema(description = "砍价活动 ID（**字符串**；null → 空串）", example = "12")
		public String bargain_id;

		@Schema(description = "发起人用户 ID（**字符串**，取 claims.user_id；null → 空串）", example = "102")
		public String user_id;

		@Schema(description = "商品名称（null → 空串）", example = "示例商品")
		public String item_name;

		@Schema(description = "市场价（**分，字符串**；null → \"0\"）", example = "19900")
		public String mkt_price;

		@Schema(description = "购买价（**分，字符串**；null → \"0\"）", example = "9900")
		public String price;

		@Schema(description = "可砍次数（**字符串**；people_range [min,max] 内随机；null → \"0\"）", example = "3")
		public String cutprice_num;

		@Schema(
				description =
						"刀位数组 [{cut,used}]：cut 为该刀金额（**分，可为负**），used 0 未用 / 1 已用。"
								+ "总额 = mkt_price - price 随机拆分；DB 为空 → **[]**；"
								+ "**非法 JSON → 嵌入 422「助力活动已完成，不能继续助力！」**",
				example = "[{\"cut\":3300,\"used\":0},{\"cut\":3400,\"used\":0},{\"cut\":3300,\"used\":0}]")
		public Object cutprice_range;

		@Schema(description = "已砍总金额（**分，字符串**；首次参与恒 \"0\"；null → \"0\"）", example = "0")
		public String cutdown_amount;

		@Schema(description = "是否已下单（**布尔**，非 true 一律 false；首次参与 false）", example = "false")
		public Boolean is_ordered;

		@Schema(description = "创建时间（Unix 秒，**字符串**；null → 空串）", example = "1765123200")
		public String created;

		@Schema(description = "更新时间（Unix 秒，**字符串**；null → 空串）", example = "1765123200")
		public String updated;
	}
}