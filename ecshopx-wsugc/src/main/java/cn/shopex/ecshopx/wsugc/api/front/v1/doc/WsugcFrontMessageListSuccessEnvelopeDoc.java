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

/**
 * 仅 OpenAPI 文档；消息列表成功信封（**标准 ApiResult**，wsugc front
 * MessageController.getMessageList → FrontUgcMessageListService.buildMessageList）。
 *
 * <p>**data 双形态**：**无命中（总数 0 或本页为空）→ 空数组 []**；否则对象 **{list, total_count}**（键按字母序）。
 *
 * <p>行结构与消息详情的格式化行同源（18 固定键 + 条件 from_userInfo/postInfo/commentInfo），
 * **但本端点传入 type 过滤值作为 filterTopType**：
 * **type=followerUser 时追加 mutal_follow**；**type=system 且 sub_type=refusePost/refuseComment 时改写 title/content**。
 *
 * <p>分页：page 缺省 1、pageSize 缺省 30（非正/非数字回落缺省，**无上限截断**）。
 * 排序 sort："{字段} [asc|desc]"，字段白名单 created/updated/message_id；
 * **created 恒按倒序**（忽略方向）；其它字段按方向排序后再追加 created 倒序；非法/缺省 → created 倒序。
 *
 * <p>副作用：无（只读 SELECT + 会员资料）。
 */
@Schema(
		name = "WsugcFrontMessageListSuccessEnvelope",
		description = "消息列表成功信封（标准 ApiResult；data 为 {list,total_count} 或空数组 []）")
public class WsugcFrontMessageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分页消息（命中 → {list,total_count}；**无命中 → 空数组 []**）",
			oneOf = {WsugcFrontMessageListDataDoc.class, List.class})
	public Object data;

	@Schema(name = "WsugcFrontMessageListData", description = "分页消息（list/total_count）")
	public static class WsugcFrontMessageListDataDoc {

		@Schema(description = "消息行（排序见 operation 描述；每行键按字母序）")
		@ArraySchema(
				arraySchema = @Schema(description = "消息行（18 固定键 + 条件嵌入）"),
				schema = @Schema(
						implementation =
								WsugcFrontMessageDetailSuccessEnvelopeDoc.WsugcFrontMessageDetailRowDoc.class))
		public List<WsugcFrontMessageDetailSuccessEnvelopeDoc.WsugcFrontMessageDetailRowDoc> list;

		@Schema(description = "命中总数（先 count 再取页；为 0 时整体返回 []）", example = "5")
		public Long total_count;

	}
}
