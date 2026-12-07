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
 * 仅 OpenAPI 文档；页面参数配置**失败**信封（**HTTP 仍 200**，Dingo 形态；文案硬编码中文）。
 *
 * <ul>
 *   <li>**小程序模板不存在**（嵌入 **400**）—— template_name 缺省/未知（custom_ 解析为 0 时先返回空态，不校验模板）</li>
 *   <li>**装修配置格式无效**（嵌入 **422**）—— params 解码后不是对象</li>
 *   <li>**自定义页面不存在**（嵌入 **422**）—— 聚合模式 custom_ 页面 ID 查无</li>
 * </ul>
 */
@Schema(
		name = "WechatFrontPageParamsSettingFailEnvelope",
		description = "页面参数配置失败信封（HTTP 200；模板不存在 400，其余 422）")
public class WechatFrontPageParamsSettingFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontPageParamsSettingFailDataDoc data;

	@Schema(name = "WechatFrontPageParamsSettingFailData")
	public static class WechatFrontPageParamsSettingFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "小程序模板不存在",
				allowableValues = {"小程序模板不存在", "装修配置格式无效", "自定义页面不存在"})
		public String message;

		@Schema(
				description = "嵌入状态码（模板不存在 400；其余 422；HTTP 均为 200）",
				example = "400",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
