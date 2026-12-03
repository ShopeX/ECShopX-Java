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
 * 仅 OpenAPI 文档；直播回放列表行（LiveRoomListService.jsonArrayToMapList：**微信 getliveinfo 返回对象逐键透传**，
 * 键集由微信接口运行时决定；本仓库代码可证实读取/写入的固定键如下）。
 * 证据来源：WxaLiveBroadcastHttpClient.fetchLiveInfoRoot（wxa/business/getliveinfo）→ room_info（action≠get_replay）
 * 或 live_replay（action=get_replay）数组元素 convertValue 透传；applyCalTimeText 读取 live_status/start_time/end_time、
 * 写入 live_time_text（**仅 room_info 分支**；live_replay 行无此键）。
 * 其余键（如微信侧直播间名称/主播/封面等）以微信官方 getliveinfo 响应为准，本服务不增删改。
 */
@Schema(name = "PromotionsLiveRoomRow",
		description = "微信直播间/回放对象透传（动态键集见微信 getliveinfo；下列为本服务读写的固定键）")
public class PromotionsLiveRoomRowDoc {

	@Schema(description = "直播状态（微信透传；**103=已结束** → 计算 live_time_text；其余值 live_time_text=\"\"；非数字按 0 处理）", example = "103")
	public Integer live_status;

	@Schema(description = "直播开始时间（微信透传 Unix 秒；103 时用于时长计算；非数字按 0）", example = "1764806400")
	public Long start_time;

	@Schema(description = "直播结束时间（微信透传 Unix 秒；103 时用于时长计算；非数字按 0）", example = "1764813600")
	public Long end_time;

	@Schema(description = "【仅 room_info 分支写入】直播时长文本（live_status=103：end-start 按 >1天/{d}天{HH}小时{mm}分{ss}秒、"
			+ ">1小时/{H}小时{mm}分{ss}秒、>1分/{m}分{ss}秒、否则 {ss}秒；其余状态 \"\"；live_replay 行无此键）",
			example = "2小时00分00秒")
	public String live_time_text;
}