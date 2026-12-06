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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 方案点赞成功信封（标准 ApiResult，front KuController.updateDesignLikeCount）。
 * 证据：{@code KujialeDesignerWorksLikeSaveService.saveLike}——
 * like：已有记录 → 异常被外层捕获统一转「点赞异常」嵌入 422（内层「已经点赞过」文案不透出）；无记录 → INSERT 点赞行 + like_count+1；
 * unlike（is_like 非字面 "true" 一律 unlike）：有记录 → DELETE + like_count−1；无记录 → 静默成功。
 * 成功恒 data={status:true}。
 */
@Schema(name = "KujialeFrontLikeSuccessEnvelope")
public class KujialeFrontLikeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "点赞结果")
	public KujialeFrontLikeDataDoc data;

	@Schema(name = "KujialeFrontLikeData")
	public static class KujialeFrontLikeDataDoc {

		@Schema(description = "恒 true（失败走嵌入 422）", example = "true")
		public Boolean status;
	}
}