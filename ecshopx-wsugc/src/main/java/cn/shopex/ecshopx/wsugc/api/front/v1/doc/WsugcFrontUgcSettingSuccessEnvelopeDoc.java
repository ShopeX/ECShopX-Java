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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；UGC 设置成功信封（**标准 ApiResult**，wsugc front
 * SettingController.getSetting → UgcSettingListReadService.loadKeyValueByCompanyAndType）。
 *
 * <p>**data 双形态**：无命中 → **空数组 []**；命中 → **键值 Map<String,String>**
 * （键=setting.keyname，值 null → 空串；按 id 倒序遍历，**同键后者覆盖**）。
 *
 * <p>**company_id 取 H5_COMPANY_ID 属性（正整数 Integer/Long），否则回落 1**（不报错、不读 query）。
 * type 缺省空串并原样参与查询（保存端缺省 point，本端不补默认）。
 *
 * <p>**固定可证键**（UgcPostPointService / 内容安全服务 / 保存端）：point_enable、point_max_day、
 * point_post_{create|like|comment|favorite|share}_get_once 与 _get_max_times_day、
 * **point.{post|like|comment}.refuse.get_once 与 .get_max_times_day（点号键名原样）**、
 * contentCheck_enable、contentCheck_url；
 * **另有点号键名原样返回**：point.{post|like|comment}.refuse.get_once 与 .get_max_times_day
 * （无法作为 Java 字段名，见 data 的 example）；其余键随保存端写入原样返回。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "WsugcFrontUgcSettingSuccessEnvelope",
		description = "UGC 设置成功信封（标准 ApiResult；data 为键值 Map 或空数组 []）")
public class WsugcFrontUgcSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "设置键值（命中 → Map<String,String>；无命中 → **空数组 []**）",
			oneOf = {WsugcFrontUgcSettingDataDoc.class, List.class},
			example = "{\"point_enable\":\"1\",\"point_max_day\":\"100\",\"point.post.refuse.get_once\":\"9920\",\"contentCheck_enable\":\"1\"}")
	public Object data;

	@Schema(
			name = "WsugcFrontUgcSettingData",
			description = "UGC 设置键值（**动态键**：键=keyname；下列为固定可证键，值均为字符串）")
	public static class WsugcFrontUgcSettingDataDoc {

		@Schema(description = "积分行为总开关", example = "1")
		public String point_enable;

		@Schema(description = "每日积分上限", example = "100")
		public String point_max_day;

		@Schema(description = "发布笔记单次积分", example = "20")
		public String point_post_create_get_once;

		@Schema(description = "发布笔记每日次数上限", example = "1")
		public String point_post_create_get_max_times_day;

		@Schema(description = "笔记点赞单次积分", example = "1")
		public String point_post_like_get_once;

		@Schema(description = "笔记点赞每日次数上限", example = "5")
		public String point_post_like_get_max_times_day;

		@Schema(description = "评论笔记单次积分", example = "2")
		public String point_post_comment_get_once;

		@Schema(description = "评论笔记每日次数上限", example = "3")
		public String point_post_comment_get_max_times_day;

		@Schema(description = "收藏笔记单次积分", example = "1")
		public String point_post_favorite_get_once;

		@Schema(description = "收藏笔记每日次数上限", example = "3")
		public String point_post_favorite_get_max_times_day;

		@Schema(description = "分享笔记单次积分", example = "1")
		public String point_post_share_get_once;

		@Schema(description = "分享笔记每日次数上限", example = "3")
		public String point_post_share_get_max_times_day;

		@Schema(description = "内容安全检测开关", example = "1")
		public String contentCheck_enable;

		@Schema(description = "内容安全检测接口基址", example = "https://api.weixin.qq.com")
		public String contentCheck_url;

	}
}
