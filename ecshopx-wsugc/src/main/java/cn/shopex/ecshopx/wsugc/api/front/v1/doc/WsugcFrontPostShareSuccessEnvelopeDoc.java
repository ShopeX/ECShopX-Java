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
 * 仅 OpenAPI 文档；分享笔记成功信封（**标准 ApiResult**，wsugc front
 * PostController.sharePost → FrontUgcPostShareService.share）。
 *
 * <p>data 恒 5 键：**post_id 原样回显入参值**（未解析，可能是字符串）、user_id、company_id、
 * share_nums（**自增后的分享数**）、message 恒「分享成功」。
 *
 * <p>**非切换语义**：每次调用分享数 +1（笔记查无时按 0 起算，但随后 UPDATE 影响 0 行会报错）。
 *
 * <p>**副作用**：UPDATE post.share_nums；写 Redis Hash ugc_share 的 {post_id}::{user_id}=1；
 * 送积分（异常吞掉）。
 */
@Schema(
		name = "WsugcFrontPostShareSuccessEnvelope",
		description = "分享笔记成功信封（标准 ApiResult；data 恒 5 键）")
public class WsugcFrontPostShareSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分享结果（恒 5 键）")
	public WsugcFrontPostShareDataDoc data;

	@Schema(name = "WsugcFrontPostShareData", description = "分享结果（5 键）")
	public static class WsugcFrontPostShareDataDoc {

		@Schema(description = "笔记 ID（**原样回显入参**，字符串入参即字符串）", example = "8001")
		public Object post_id;

		@Schema(description = "分享人会员 ID（数值）", example = "102")
		public Long user_id;

		@Schema(description = "公司 ID（claims 值，≤0 归 1）", example = "38")
		public Long company_id;

		@Schema(description = "自增后的分享数（原值 null/查无按 0 起算再 +1）", example = "4")
		public Integer share_nums;

		@Schema(description = "结果文案，恒「分享成功」", example = "分享成功")
		public String message;
	}
}
