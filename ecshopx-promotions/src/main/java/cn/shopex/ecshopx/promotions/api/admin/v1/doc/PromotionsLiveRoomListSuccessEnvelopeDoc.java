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
import java.util.List;

/**
 * 仅 OpenAPI 文档；直播回放列表成功信封（标准 ApiResult，ActivityPromotionsController.getLiveRooms）。
 * data 恒 2 键 **list（在前）/total_count（在后，微信 total 透传，缺省 0）**。
 * 行=微信 getliveinfo room_info（默认）或 live_replay（action=get_replay）对象透传 + room_info 分支 live_time_text。
 * **实时调用微信接口**（wxa/business/getliveinfo，start=(page-1)*pageSize、limit=pageSize）；无本地库读写。
 * GET 不触发 @ShopLog。@Activated(routeAlias="promotions.liverooms")。
 */
@Schema(name = "PromotionsLiveRoomListSuccessEnvelope")
public class PromotionsLiveRoomListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键，list 在前）")
	public PromotionsLiveRoomListDataDoc data;

	@Schema(name = "PromotionsLiveRoomListData")
	public static class PromotionsLiveRoomListDataDoc {

		@Schema(description = "直播间/回放行数组（微信对象透传；非数组/缺失 → []）")
		public List<PromotionsLiveRoomRowDoc> list;

		@Schema(description = "总数（微信 total 透传 Long；缺失/非数字 → 0）", example = "1")
		public Long total_count;
	}
}