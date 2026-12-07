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
 * 仅 OpenAPI 文档；回放列表成功信封（标准 ApiResult，promotions front
 * LiveBroadcastController.getReplayList → LiveRoomListService.getReplayList）。
 *
 * <p>证据：data 恒 2 键 {list, total_count}。**实时调用微信 wxa/business/getliveinfo**
 * （**action=get_replay**、roomid=room_id、start=(page-1)*page_size、limit=page_size），
 * 取响应 {@code live_replay} 数组**逐键透传**，{@code total} → total_count（缺失 → 0）。
 *
 * <p>**与 /live/list 的关键差异**：本端点**不调用 applyCalTimeText**，
 * 因此行内**没有 live_time_text 键**；行键集完全由微信 live_replay 元素决定（动态键集）。
 *
 * <p>副作用：调用微信第三方接口；无本地库读写。
 */
@Schema(name = "PromotionsFrontReplayListSuccessEnvelope")
public class PromotionsFrontReplayListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "回放列表（恒 2 键）")
	public PromotionsFrontReplayListDataDoc data;

	@Schema(name = "PromotionsFrontReplayListData")
	public static class PromotionsFrontReplayListDataDoc {

		@Schema(
				description =
						"回放行数组（**微信 live_replay 元素逐键透传，动态键集**，以微信 getliveinfo 响应为准；"
								+ "**本端点不写 live_time_text**）。非数组/缺失 → []。"
								+ "样例元素形如 {\"room_id\":123,\"start_time\":1764806400,\"end_time\":1764813600}",
				example = "[{\"room_id\":123,\"start_time\":1764806400,\"end_time\":1764813600}]")
		@ArraySchema(
				arraySchema = @Schema(description = "微信 live_replay 元素（动态键集）"),
				schema = @Schema(type = "object", implementation = Object.class))
		public List<Object> list;

		@Schema(description = "总数（微信 total 透传；缺失/非数字 → 0）", example = "1")
		public Long total_count;
	}
}