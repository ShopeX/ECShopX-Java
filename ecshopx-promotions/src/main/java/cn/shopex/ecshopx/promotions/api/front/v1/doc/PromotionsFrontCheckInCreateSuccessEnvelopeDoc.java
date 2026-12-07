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
 * 仅 OpenAPI 文档；签到成功信封（标准 ApiResult，promotions front
 * CheckInController.createCheckIn → CheckInFrontCreateService.createCheckIn）。
 *
 * <p>证据：data 恒 **6 键**（id/company_id/user_id 经 {@code intValue()} 窄化为 int；
 * **不含 updated**）。create_time 是 **yyyyMMdd 整数**（非 Unix 秒），tag 为
 * 「当月已有签到数 + 1」的**字符串**。
 *
 * <p>副作用（@Transactional）：查重（company_id+user_id+create_time LIMIT 1，命中 → 422）→
 * 统计当月签到数 → INSERT promotion_check_in → 回读（缺失 → 422）。无异步、无第三方调用。
 */
@Schema(name = "PromotionsFrontCheckInCreateSuccessEnvelope")
public class PromotionsFrontCheckInCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建签到记录（恒 6 键，无 updated）")
	public PromotionsFrontCheckInCreateRowDoc data;

	@Schema(name = "PromotionsFrontCheckInCreateRow", description = "签到记录（6 键）")
	public static class PromotionsFrontCheckInCreateRowDoc {

		@Schema(description = "签到记录主键（**int 窄化**）", example = "501")
		public Integer id;

		@Schema(description = "公司 ID（**int 窄化**）", example = "38")
		public Integer company_id;

		@Schema(description = "会员 ID（**int 窄化**；取自 claims.user_id）", example = "102")
		public Integer user_id;

		@Schema(description = "签到日（**yyyyMMdd 整数**，非 Unix 秒；Asia/Shanghai）", example = "20261207")
		public Integer create_time;

		@Schema(description = "当月第几次签到（**字符串**；= 当月已有签到数 + 1）", example = "3")
		public String tag;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;
	}
}