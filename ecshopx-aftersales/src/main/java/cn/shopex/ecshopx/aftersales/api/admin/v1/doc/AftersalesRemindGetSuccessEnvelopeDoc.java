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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后提醒内容获取成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AftersalesRemindService.getRemind}：固定 intro/is_open 两键 + Redis 存储 map 的其余键透传回显，
 * 含设置接口写入的 company_id；未配置/解析失败返回默认 {intro:"",is_open:false}）。
 */
@Schema(name = "AftersalesRemindGetSuccessEnvelope")
public class AftersalesRemindGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提醒内容")
	public AftersalesRemindGetDataDoc data;

	@Schema(name = "AftersalesRemindGetData")
	public static class AftersalesRemindGetDataDoc {

		@Schema(description = "提醒内容（存储原样转字符串，可含 HTML 标签；未配置空串）", example = "亲，退货前请先联系客服确认地址哦")
		public String intro;

		@Schema(description = "是否开启（存储字符串 ==\"true\" 才为 true；未配置 false）", example = "true")
		public Boolean is_open;

		@Schema(
				description =
						"公司 id（透传键：设置接口整包存储时由 JWT 覆写写入，读取原样回显；未配置时无此键。"
								+ "设置时传入的其他未识别键也会同样透传回显）",
				example = "1")
		public Object company_id;
	}
}