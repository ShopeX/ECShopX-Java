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
 * 仅 OpenAPI 文档；签到列表成功信封（标准 ApiResult，promotions front
 * CheckInController.getCheckInList → CheckInFrontListService.getCheckInList）。
 *
 * <p>证据：data 恒 2 键 {total_count,list}。**total_count 是区间内全量计数（int）**，
 * 而 **list 固定取第 1 页、每页 100 条**（{@code new Page<>(1, 100, false)}，**无分页入参**），
 * 故 total_count 可能大于 list.size()。**无 ORDER BY**（顺序由 DB 默认决定）。
 *
 * <p>区间按 check_type（忽略大小写）：
 * <ul>
 *   <li>month（缺省）：start_date 缺省 → 本月 1 号；end_date 缺省 → **start 所在月的月末**</li>
 *   <li>week：start_date 缺省 → 本周周一（Locale.CHINA）；end_date 缺省 → **本周周日（按今天算，不跟随 start_date）**</li>
 *   <li>其他值：start_date 缺省 → 今天；end_date 缺省 → 与 start 同一天</li>
 * </ul>
 * 显式日期依次尝试 yyyyMMdd / yyyy-MM-dd / 10 位 Unix 秒；**全部不匹配或非法 → 回落 1970-01-01（不报错）**。
 * 过滤按 create_time（yyyyMMdd 整数）区间闭区间。
 *
 * <p>行 6 键（**id/company_id/user_id 为 Long，与签到创建端的 int 窄化不同**；无 updated）。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "PromotionsFrontCheckInListSuccessEnvelope")
public class PromotionsFrontCheckInListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "签到记录（恒 2 键）")
	public PromotionsFrontCheckInListDataDoc data;

	@Schema(name = "PromotionsFrontCheckInListData")
	public static class PromotionsFrontCheckInListDataDoc {

		@Schema(description = "区间内全量计数（**可能大于 list.size()，list 固定前 100 条**）", example = "3")
		public Integer total_count;

		@ArraySchema(
				maxItems = 100,
				arraySchema = @Schema(description = "签到行（6 键；**固定第 1 页 100 条，无排序保证**；无数据 → []）"),
				schema = @Schema(implementation = PromotionsFrontCheckInListRowDoc.class))
		public List<PromotionsFrontCheckInListRowDoc> list;
	}

	@Schema(name = "PromotionsFrontCheckInListRow", description = "签到记录行（6 键）")
	public static class PromotionsFrontCheckInListRowDoc {

		@Schema(description = "签到记录主键（**Long**）", example = "501")
		public Long id;

		@Schema(description = "公司 ID（**Long**）", example = "38")
		public Long company_id;

		@Schema(description = "会员 ID（**Long**）", example = "102")
		public Long user_id;

		@Schema(description = "签到日（**yyyyMMdd 整数**，非 Unix 秒）", example = "20261207")
		public Integer create_time;

		@Schema(description = "当月第几次签到（字符串；可 null）", example = "3")
		public String tag;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;
	}
}