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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取外部链接配置成功信封，对应
 * {@code ApiResult.ok(WebUrlSettingRedisService.readPayload(companyId))}（返回类型 Object，多形态透传）。
 * 常规存储形态为保存侧 FOUR_KEYS 四键对象（mycoach/aftersales/classhour/arranged，值原样透传，缺失存 null）；
 * readPayload 亦透传数组/标量/JSON null；Redis 缺失/空白/读取失败 → []；解析失败 → null。
 */
@Schema(name = "CompanysWebUrlSettingGetSuccessEnvelope")
public class CompanysWebUrlSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "外部链接配置（多形态透传）：常规为四键对象（CompanysWebUrlSettingGetFourKeys，"
					+ "mycoach/aftersales/classhour/arranged）；亦可能为数组/标量/JSON null（存储原样解码）；"
					+ "Redis 缺失/空白/读取失败 → []；解析失败 → null",
			oneOf = {CompanysWebUrlSettingGetFourKeysDoc.class})
	public Object data;

	@Schema(
			name = "CompanysWebUrlSettingGetFourKeys",
			description = "保存侧固定四键对象（值原样透传，通常为 URL 字符串或 null）")
	public static class CompanysWebUrlSettingGetFourKeysDoc {

		@Schema(description = "我的教练外部链接（保存侧缺失存 null；值原样透传）",
				example = "https://example.com/mycoach", nullable = true)
		public Object mycoach;

		@Schema(description = "售后外部链接（保存侧缺失存 null；值原样透传）",
				example = "https://example.com/aftersales", nullable = true)
		public Object aftersales;

		@Schema(description = "课时外部链接（保存侧缺失存 null；值原样透传）",
				example = "https://example.com/classhour", nullable = true)
		public Object classhour;

		@Schema(description = "预约外部链接（保存侧缺失存 null；值原样透传）",
				example = "https://example.com/arranged", nullable = true)
		public Object arranged;
	}
}