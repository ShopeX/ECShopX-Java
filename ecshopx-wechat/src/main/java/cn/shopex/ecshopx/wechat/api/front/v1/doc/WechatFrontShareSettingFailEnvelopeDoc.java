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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分享设置**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**不存在的多语言配置,请检查 application.yml 中 langue.list 配置** ——
 * 服务未配置多语言列表（先于 Redis 读取校验）。
 */
@Schema(
		name = "WechatFrontShareSettingFailEnvelope",
		description = "分享设置业务失败信封（HTTP 200，data.status_code=422）")
public class WechatFrontShareSettingFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontShareSettingFailDataDoc data;

	@Schema(name = "WechatFrontShareSettingFailData")
	public static class WechatFrontShareSettingFailDataDoc {

		@Schema(
				description = "错误文案，固定「不存在的多语言配置,请检查 application.yml 中 langue.list 配置」",
				example = "不存在的多语言配置,请检查 application.yml 中 langue.list 配置")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
