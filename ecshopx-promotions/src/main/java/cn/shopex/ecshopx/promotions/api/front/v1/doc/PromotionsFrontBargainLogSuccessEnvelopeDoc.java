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
 * 仅 OpenAPI 文档；砍价助力成功信封（标准 ApiResult，promotions front
 * UserBargainsController.createBargainLog → UserBargainCreateBargainLogService.createBargainLog）。
 *
 * <p>证据：data 恒 **12 键**（新建 BargainLog 行原样回填）。nickname/headimgurl 经
 * {@code readTrimmedNullable}：空白 → **null**（不是空串）。cutdown_num 取自 cutprice_range 首个未用槽位的 cut（分）。
 *
 * <p>副作用（类级 @Transactional）：INSERT promotions_bargain_log →
 * UPDATE promotions_user_bargains（cutprice_range 标记该槽 used=1、updated；
 * **cutdown_amount 用 setSql 自增**避免 TOCTOU 绝对覆盖；影响行数 ≠1 → 422 回滚）；
 * **砍到底价且未下单时 afterCommit 异步派发**砍价完成短信通知 Job。
 */
@Schema(name = "PromotionsFrontBargainLogSuccessEnvelope")
public class PromotionsFrontBargainLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建砍价助力记录（恒 12 键）")
	public PromotionsFrontBargainLogRowDoc data;

	@Schema(name = "PromotionsFrontBargainLogRow", description = "砍价助力记录（12 键）")
	public static class PromotionsFrontBargainLogRowDoc {

		@Schema(description = "砍价记录主键（自增回填）", example = "501")
		public Long bargain_log_id;

		@Schema(description = "公司 ID（服务端从请求属性解析）", example = "38")
		public Long company_id;

		@Schema(description = "公众号 appid（**取自 claims.woa_appid**，可空串）", example = "wx0987654321fedcba")
		public String authorizer_appid;

		@Schema(description = "小程序 appid（**取自 claims.wxapp_appid**，可空串）", example = "wx1234567890abcdef")
		public String wxa_appid;

		@Schema(description = "砍价活动 ID", example = "12")
		public Long bargain_id;

		@Schema(description = "被助力的发起人会员 ID", example = "102")
		public Long user_id;

		@Schema(description = "助力人微信 openid（**取自 claims.open_id**）", example = "oABC1234567890")
		public String open_id;

		@Schema(description = "助力人昵称（取自 claims.nickname；**空白 → null**）", example = "微信昵称")
		public String nickname;

		@Schema(description = "助力人头像（取自 claims.headimgurl；**空白 → null**）", example = "https://cdn.example.com/h.jpg")
		public String headimgurl;

		@Schema(description = "本次砍掉金额（**分**；取 cutprice_range 首个未用槽位的 cut）", example = "500")
		public Integer cutdown_num;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;
	}
}