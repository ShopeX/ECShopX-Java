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
 * 仅 OpenAPI 文档；H5 方案浏览量失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code KuController.updateDesignViewCount}——body 缺失/design_id/plan_id 空白 → 「参数错误」；
 * {@code updateViewCountReturningRow}——方案查无 → 「未查询到更新数据」（区别详情端查无返回空形态）。
 */
@Schema(
		name = "KujialeFrontViewcountBizFailEnvelope",
		description = "方案浏览量失败包装信封（HTTP 200，data.status_code=422）")
public class KujialeFrontViewcountBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeFrontViewcountBizFailDataDoc data;

	@Schema(name = "KujialeFrontViewcountBizFailData")
	public static class KujialeFrontViewcountBizFailDataDoc {

		@Schema(description = "错误文案（参数错误 / 未查询到更新数据）", example = "未查询到更新数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}