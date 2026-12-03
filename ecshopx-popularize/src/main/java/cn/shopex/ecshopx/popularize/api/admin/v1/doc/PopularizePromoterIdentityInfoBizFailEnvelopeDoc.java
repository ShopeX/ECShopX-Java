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
 * 仅 OpenAPI 文档；获取推广员身份详情参数失败信封（HTTP 仍 200）：
 * id 均空白/非数字/<1 → BadRequestException → 类级 DINGO_422 →
 * {@code {"data":{message:"ID错误",status_code:422}}}。查无不报错（成功 data=[]）。
 */
@Schema(
		name = "PopularizePromoterIdentityInfoBizFailEnvelope",
		description = "参数失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterIdentityInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterIdentityInfoBizFailDataDoc data;

	@Schema(name = "PopularizePromoterIdentityInfoBizFailData")
	public static class PopularizePromoterIdentityInfoBizFailDataDoc {

		@Schema(description = "错误文案，固定「ID错误」", example = "ID错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}