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
 * 仅 OpenAPI 文档；笔记列表成功信封（**标准 ApiResult**，wsugc front
 * PostController.getPostList → FrontUgcPostListService.buildH5List）。
 *
 * <p>**data 双形态**：**本页无记录 → 空数组 []**；否则对象 {list, total_count}（键按字母序）。
 *
 * <p>行由 postToSnakeMap 生成，但 **SQL 只 select 13 列**（post_id/user_id/company_id/title/cover/status/
 * created/badges/topics/p_order/likes/video/source），**未选中的列为 null**；
 * 随后语言覆盖 + 列表展示派生（created_text/status/status_text/userInfo（**空 userInfo 转 []**）/
 * like_status/favorite_status/follow_status/favorite_nums/user_id_auth，
 * ai_verify_time/manual_verify_time 转字符串，空拒绝原因键被移除，mobile/ip 非 null 时移除）。
 * **列表不展开 topics/goods**（与详情不同），badges 有效值仍展开。
 *
 * <p>副作用：无（只读 SELECT/Redis + 会员资料）。
 */
@Schema(
		name = "WsugcFrontPostListSuccessEnvelope",
		description = "笔记列表成功信封（标准 ApiResult；data 为 {list,total_count} 或空数组 []）")
public class WsugcFrontPostListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分页笔记（本页有记录 → {list,total_count}；**无记录 → 空数组 []**）",
			oneOf = {WsugcFrontPostListDataDoc.class, List.class})
	public Object data;

	@Schema(name = "WsugcFrontPostListData", description = "分页笔记（list/total_count）")
	public static class WsugcFrontPostListDataDoc {

		@Schema(description = "笔记行（p_order 升序 → 排序字段 → mobile 升序；行键按字母序）")
		@ArraySchema(
				arraySchema = @Schema(description = "笔记行（未 select 的列为 null）"),
				schema = @Schema(
						implementation =
								WsugcFrontPostDetailSuccessEnvelopeDoc.WsugcFrontPostDetailInfoDoc.class))
		public List<WsugcFrontPostDetailSuccessEnvelopeDoc.WsugcFrontPostDetailInfoDoc> list;

		@Schema(description = "命中总数（分页 count）", example = "12")
		public Long total_count;
	}
}
