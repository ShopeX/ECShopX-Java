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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；关注/取消关注**失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**缺少必填字段: user_id**（嵌入 **400**）—— 合并后不含 user_id 键（BadRequestException）</li>
 *   <li>**粉丝id不能为空！**（嵌入 **422**）—— claims 无有效 user_id（local 下可 body 兜底）</li>
 *   <li>**不能关注自己！**（嵌入 **422**）—— 博主 ID 与粉丝 ID 相同</li>
 *   <li>**未查询到更新数据**（嵌入 **422**）—— 切换分支回读为空</li>
 * </ul>
 */
@Schema(
		name = "WsugcFrontFollowerCreateFailEnvelope",
		description = "关注/取消关注失败信封（HTTP 200；缺字段 400，其余 422）")
public class WsugcFrontFollowerCreateFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontFollowerCreateFailDataDoc data;

	@Schema(name = "WsugcFrontFollowerCreateFailData")
	public static class WsugcFrontFollowerCreateFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "不能关注自己！",
				allowableValues = {"缺少必填字段: user_id", "粉丝id不能为空！", "不能关注自己！", "未查询到更新数据"})
		public String message;

		@Schema(
				description = "嵌入状态码（缺 user_id 400；其余 422；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
