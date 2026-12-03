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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存模板设置业务失败信封（HTTP 仍 200）：
 * PointsmallTemplateSettingValidator 抛 ResourceException → GlobalExceptionHandler DINGO（嵌入缺省 422）→
 * {@code {"data":{message,status_code:422}}}。
 * message：PC端Banner轮播图最多可设置4张 / 积分区间最少设置1组 / 积分区间最多可设置5组 / 请设置完整的积分区间。
 */
@Schema(
		name = "PointsmallTemplateSettingSaveBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallTemplateSettingSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallTemplateSettingSaveBizFailDataDoc data;

	@Schema(name = "PointsmallTemplateSettingSaveBizFailData")
	public static class PointsmallTemplateSettingSaveBizFailDataDoc {

		@Schema(description = "错误文案：PC端Banner轮播图最多可设置4张 / 积分区间最少设置1组 / 积分区间最多可设置5组 / 请设置完整的积分区间",
				example = "积分区间最少设置1组")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}