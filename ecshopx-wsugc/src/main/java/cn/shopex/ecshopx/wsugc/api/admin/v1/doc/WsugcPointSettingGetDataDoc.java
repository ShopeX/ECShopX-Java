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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取积分设置成功 data（**键值 Map<String,String>，键=setting.keyname 运行时决定**；无行 → data=[]）。
 * 固定可证键（证据 UgcPostPointService.JOURNAL_META/isPointEnabled/checkPointMaxDay 与保存端 contentCheck_url）：
 * point_enable、point_max_day、point_post_{create|like|comment|favorite|share}_get_once / _get_max_times_day（下划线）、
 * point.{post|like|comment}.refuse.get_once / .get_max_times_day（**点号键名原样**）、contentCheck_url。
 * 值=DB value（null → 空串）；同 keyname 多行按 id 倒序后者覆盖；其余键随保存端写入原样返回。
 */
@Schema(name = "WsugcPointSettingGetData")
public class WsugcPointSettingGetDataDoc {

	@Schema(description = "积分开关", example = "1")
	public String point_enable;

	@Schema(description = "每日积分上限", example = "100")
	public String point_max_day;

	@Schema(description = "发布笔记单次积分", example = "20")
	public String point_post_create_get_once;

	@Schema(description = "发布笔记每日次数上限", example = "1")
	public String point_post_create_get_max_times_day;

	@Schema(description = "笔记点赞单次积分", example = "2")
	public String point_post_like_get_once;

	@Schema(description = "笔记点赞每日次数上限", example = "5")
	public String point_post_like_get_max_times_day;

	@Schema(description = "评论笔记单次积分", example = "5")
	public String point_post_comment_get_once;

	@Schema(description = "评论笔记每日次数上限", example = "3")
	public String point_post_comment_get_max_times_day;

	@Schema(description = "收藏笔记单次积分", example = "2")
	public String point_post_favorite_get_once;

	@Schema(description = "收藏笔记每日次数上限", example = "3")
	public String point_post_favorite_get_max_times_day;

	@Schema(description = "分享笔记单次积分", example = "3")
	public String point_post_share_get_once;

	@Schema(description = "分享笔记每日次数上限", example = "3")
	public String point_post_share_get_max_times_day;

	@Schema(description = "拒绝笔记单次扣分（实际键名 point.post.refuse.get_once，点号原样；此字段名仅示意）", example = "9920")
	public String point_post_refuse_get_once;

	@Schema(description = "拒绝笔记每日次数上限（实际键名 point.post.refuse.get_max_times_day）", example = "1")
	public String point_post_refuse_get_max_times_day;

	@Schema(description = "拒绝点赞笔记单次扣分（实际键名 point.like.refuse.get_once）", example = "2")
	public String point_like_refuse_get_once;

	@Schema(description = "拒绝点赞笔记每日次数上限（实际键名 point.like.refuse.get_max_times_day）", example = "1")
	public String point_like_refuse_get_max_times_day;

	@Schema(description = "拒绝评论笔记单次扣分（实际键名 point.comment.refuse.get_once）", example = "5")
	public String point_comment_refuse_get_once;

	@Schema(description = "拒绝评论笔记每日次数上限（实际键名 point.comment.refuse.get_max_times_day）", example = "1")
	public String point_comment_refuse_get_max_times_day;

	@Schema(description = "微信内容检测 base-uri", example = "")
	public String contentCheck_url;
}
