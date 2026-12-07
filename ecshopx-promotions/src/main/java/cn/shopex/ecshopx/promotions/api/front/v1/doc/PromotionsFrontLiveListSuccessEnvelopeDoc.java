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
 * 仅 OpenAPI 文档；直播列表成功信封（标准 ApiResult，promotions front
 * LiveBroadcastController.getLiveList → LiveRoomListService.getLiveList）。
 *
 * <p>证据：data 恒 2 键 **list（在前）/ total_count（在后）**。
 * **实时调用微信 wxa/business/getliveinfo**（action=""、roomid=""、start=(page-1)*page_size、limit=page_size），
 * 取响应 {@code room_info} 数组**逐键透传**，{@code total} 透传为 total_count（缺失 → 0）。
 *
 * <p>行内键集由微信接口运行时决定；本服务只**读取** live_status/start_time/end_time 并**写入** live_time_text
 * （live_status=103 已结束 → 时长分级文本；其余状态 → 空串）。
 *
 * <p>副作用：调用微信第三方接口；**无本地库读写**。
 */
@Schema(name = "PromotionsFrontLiveListSuccessEnvelope")
public class PromotionsFrontLiveListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "直播列表（恒 2 键，list 在前）")
	public PromotionsFrontLiveListDataDoc data;

	@Schema(name = "PromotionsFrontLiveListData")
	public static class PromotionsFrontLiveListDataDoc {

		@ArraySchema(
				arraySchema = @Schema(description = "直播间行（微信 room_info 对象透传 + live_time_text；非数组/缺失 → []）"),
				schema = @Schema(implementation = PromotionsFrontLiveRoomRowDoc.class))
		public List<PromotionsFrontLiveRoomRowDoc> list;

		@Schema(description = "总数（微信 total 透传；缺失/非数字 → 0）", example = "1")
		public Long total_count;
	}

	/**
	 * 直播间行：**微信 getliveinfo 的 room_info 元素逐键透传**（键集运行时决定，如直播间名称/主播/封面等以微信官方响应为准），
	 * 本服务不增删改，只额外写入 live_time_text。下列 4 键是本仓库代码可证实读取/写入的固定键。
	 */
	@Schema(
			name = "PromotionsFrontLiveRoomRow",
			description =
					"微信直播间对象透传（**动态键集**，以微信 getliveinfo 响应为准）+ 本服务写入的 live_time_text。"
							+ "样例 {\"live_status\":103,\"start_time\":1764806400,\"end_time\":1764813600,\"live_time_text\":\"2小时00分00秒\"}")
	public static class PromotionsFrontLiveRoomRowDoc {

		@Schema(
				description = "直播状态（微信透传；**103=已结束** → 计算 live_time_text；其余值 → 空串；非数字按 0）",
				example = "103")
		public Integer live_status;

		@Schema(description = "直播开始时间（微信透传 Unix 秒；103 时用于时长计算；非数字按 0）", example = "1764806400")
		public Long start_time;

		@Schema(description = "直播结束时间（微信透传 Unix 秒；103 时用于时长计算；非数字按 0）", example = "1764813600")
		public Long end_time;

		@Schema(
				description =
						"**本服务写入**的直播时长文本：live_status=103 时按 end-start 分级"
								+ "（>1天 → {d}天{H}小时{m}分{s}秒；>1小时 → {H}小时{m}分{s}秒；>1分 → {m}分{s}秒；否则 {s}秒）；"
								+ "其余状态恒空串",
				example = "2小时00分00秒")
		public String live_time_text;
	}
}