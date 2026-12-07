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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；成为推广员业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（PromoterChangePromoterService.changePromoter，本入口 force=false/params=null 可达路径）：
 * 不满足条件（资格校验失败）；更新失败（INSERT 后回读缺失/UPDATE 0 行）；数据异常（既有行 company 不符）；
 * 该用户已经是推广员（is_promoter=1）。
 */
@Schema(
		name = "PopularizeFrontChangePromoterBizFailEnvelope",
		description = "成为推广员业务失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontChangePromoterBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontChangePromoterBizFailDataDoc data;

	@Schema(name = "PopularizeFrontChangePromoterBizFailData")
	public static class PopularizeFrontChangePromoterBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 4 条）", example = "该用户已经是推广员")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}