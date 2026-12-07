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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺模板详情**失败**信封（**HTTP 仍 200**，Dingo 形态；文案均硬编码中文）。
 *
 * <ul>
 *   <li>**当前店铺不存在**（嵌入 **422**）—— distributor_id 缺省/空白/非数字/&lt;1 均归 0，
 *       或按 (company_id, 该 ID) 查不到门店</li>
 *   <li>**当前店铺已失效**（嵌入 **422**）—— 门店行 is_valid 非字符串 "true"</li>
 *   <li>**装修配置格式无效**（嵌入 **422**）—— 组件 params 解码后不是对象</li>
 *   <li>**缺少company_id**（嵌入 **400**）—— company 上下文缺失/非数字/≤0</li>
 *   <li>**缺少模板展示类型**（嵌入 **400**，**注意与 /detail 的 422 不同**）—— template_name 缺省/空白</li>
 * </ul>
 */
@Schema(
		name = "ThemeFrontPagesTemplateShopDetailFailEnvelope",
		description = "店铺模板详情失败信封（HTTP 200；店铺/配置类 422，参数类 400）")
public class ThemeFrontPagesTemplateShopDetailFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontPagesTemplateShopDetailFailDataDoc data;

	@Schema(name = "ThemeFrontPagesTemplateShopDetailFailData")
	public static class ThemeFrontPagesTemplateShopDetailFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "当前店铺不存在",
				allowableValues = {
					"当前店铺不存在", "当前店铺已失效", "装修配置格式无效", "缺少company_id", "缺少模板展示类型"
				})
		public String message;

		@Schema(
				description = "嵌入状态码（店铺/配置类 422；company 与模板类型缺失 400；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
