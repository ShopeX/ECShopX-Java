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
 * 仅 OpenAPI 文档；删除笔记成功信封（**标准 ApiResult**，wsugc front
 * PostController.deletePost → FrontUgcPostDeleteService.deleteByMember）。
 *
 * <p>data 恒 2 键：**post_id**（**标量删除回显数值 long；批量删除回显数组**，元素为可解析则数值否则 trim 字符串）
 * 与 **message 恒「删除成功」**。
 *
 * <p>**软删**：UPDATE post SET disabled=1 WHERE post_id IN(...)；**不校验影响行数**（不存在的 ID 也返回成功）。
 *
 * <p>归属校验只针对**查得到的行**：任一属于他人即报错；查不到的 ID 被忽略。
 */
@Schema(
		name = "WsugcFrontPostDeleteSuccessEnvelope",
		description = "删除笔记成功信封（标准 ApiResult；data={post_id,message}）")
public class WsugcFrontPostDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 2 键）")
	public WsugcFrontPostDeleteDataDoc data;

	@Schema(name = "WsugcFrontPostDeleteData", description = "删除结果（post_id/message）")
	public static class WsugcFrontPostDeleteDataDoc {

		@Schema(
				description = "被删除的笔记 ID（**标量请求回显数值；批量请求回显数组**）",
				oneOf = {Long.class, Long[].class},
				example = "8001")
		public Object post_id;

		@Schema(description = "结果文案，恒「删除成功」", example = "删除成功")
		public String message;
	}
}
