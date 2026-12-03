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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置推广员等级业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException（无嵌入码）→ 类级 DINGO_422 →
 * {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：请求参数错误（upgrade/filter/grade 非对象，含空 body）/ 请最少选择一个升级条件 /
 * 请填写等级名称 / 请填写升级直属下线数量 / 请填写升级销售总额。
 */
@Schema(
		name = "PopularizePromoterConfigSetBizFailEnvelope",
		description = "参数/校验失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterConfigSetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterConfigSetBizFailDataDoc data;

	@Schema(name = "PopularizePromoterConfigSetBizFailData")
	public static class PopularizePromoterConfigSetBizFailDataDoc {

		@Schema(
				description =
						"错误文案：请求参数错误 / 请最少选择一个升级条件 / 请填写等级名称 / 请填写升级直属下线数量 / 请填写升级销售总额",
				example = "请最少选择一个升级条件")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}