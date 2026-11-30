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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；轮播图失败信封（**plain Dingo，无 code/msg 外层**，HTTP 200）。
 * distributor_id 校验失败（ResourceException 携带 fieldErrors，控制器 @ExceptionHandler 写出）→ {data:{message:参数错误., errors:{distributor_id}, status_code:422}}；
 * company_id 无效（BadRequest）→ {data:{message:company_id 无效, status_code:422}}（无 errors）。
 */
@Schema(name = "DistributionShopScreenSliderGetFailEnvelope", description = "轮播图失败（plain Dingo，data.status_code=422，可选 errors）")
public class DistributionShopScreenSliderGetFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DistributionShopScreenSliderGetFailDataDoc data;

	@Schema(name = "DistributionShopScreenSliderGetFailData")
	public static class DistributionShopScreenSliderGetFailDataDoc {

		@Schema(description = "错误文案：参数错误. / company_id 无效", example = "参数错误.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段校验错误（仅 distributor_id 校验失败时出现）", nullable = true)
		public DistributionShopScreenSliderGetFailErrorsDoc errors;
	}

	@Schema(name = "DistributionShopScreenSliderGetFailErrors")
	public static class DistributionShopScreenSliderGetFailErrorsDoc {

		@ArraySchema(
				schema = @Schema(type = "string", example = "distributor_id 不能为空"),
				arraySchema = @Schema(description = "distributor_id 校验错误码列表（不能为空 / 必须为整数 / 不能小于 0）"))
		public List<String> distributor_id;
	}
}