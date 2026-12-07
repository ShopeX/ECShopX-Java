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

package cn.shopex.ecshopx.thirdparty.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；地图 Key **业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}；文案硬编码中文）。
 *
 * <ul>
 *   <li>**地图配置缓存服务异常，请稍后重试** —— Redis 读/写/加锁异常（防击穿缓存层）</li>
 *   <li>**操作失败！缓存时间必须大于0秒** —— 缓存层 TTL 参数非法（本端点固定 60，正常不可达）</li>
 * </ul>
 */
@Schema(
		name = "ThirdPartyFrontMapKeyBizFailEnvelope",
		description = "地图 Key 业务失败信封（HTTP 200，data.status_code=422）")
public class ThirdPartyFrontMapKeyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThirdPartyFrontMapKeyBizFailDataDoc data;

	@Schema(name = "ThirdPartyFrontMapKeyBizFailData")
	public static class ThirdPartyFrontMapKeyBizFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "地图配置缓存服务异常，请稍后重试",
				allowableValues = {"地图配置缓存服务异常，请稍后重试", "操作失败！缓存时间必须大于0秒"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
