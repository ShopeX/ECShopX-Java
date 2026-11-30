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
 * 仅 OpenAPI 文档；添加广告失败信封（**plain Dingo，无 code/msg 外层**，HTTP 200）。
 * 字段校验失败（ResourceException 携带 fieldErrors，控制器 @ExceptionHandler 写出）→ {data:{message:参数错误., errors:{title/media_url/thumb_img/media_type}, status_code:422}}；
 * 其他 BadRequest（广告参数出错 / 广告必填 / distributor_id 格式错误 / company_id 无效）/ ResourceException（保存失败）→ {data:{message, status_code:422}}（无 errors）。
 */
@Schema(name = "DistributionShopScreenAdAddFailEnvelope", description = "添加广告失败（plain Dingo，data.status_code=422，可选 errors）")
public class DistributionShopScreenAdAddFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DistributionShopScreenAdAddFailDataDoc data;

	@Schema(name = "DistributionShopScreenAdAddFailData")
	public static class DistributionShopScreenAdAddFailDataDoc {

		@Schema(description = "错误文案：参数错误. / 广告参数出错 / 广告必填 / distributor_id 格式错误 / company_id 无效 / 保存失败", example = "参数错误.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段校验错误（仅字段校验失败时出现）", nullable = true)
		public DistributionShopScreenAdAddFailErrorsDoc errors;
	}

	@Schema(name = "DistributionShopScreenAdAddFailErrors")
	public static class DistributionShopScreenAdAddFailErrorsDoc {

		@ArraySchema(schema = @Schema(type = "string", example = "请填写标题"),
				arraySchema = @Schema(description = "title 校验错误码列表"))
		public List<String> title;

		@ArraySchema(schema = @Schema(type = "string"),
				arraySchema = @Schema(description = "media_url 校验错误码列表"))
		public List<String> media_url;

		@ArraySchema(schema = @Schema(type = "string"),
				arraySchema = @Schema(description = "thumb_img 校验错误码列表"))
		public List<String> thumb_img;

		@ArraySchema(schema = @Schema(type = "string", example = "必须是 image 或 video"),
				arraySchema = @Schema(description = "media_type 校验错误码列表"))
		public List<String> media_type;
	}
}