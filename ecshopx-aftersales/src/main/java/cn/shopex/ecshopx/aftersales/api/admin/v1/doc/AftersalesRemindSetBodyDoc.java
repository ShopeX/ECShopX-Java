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
 * 仅 OpenAPI 文档；售后提醒内容设置请求体（{@code AftersalesRemindService.setRemind} 校验的 2 键）。
 * JSON body 与 query/form 双通道合并（body 优先）。整个 merged map 原样序列化覆盖写 Redis
 * aftersalesRemind:{company_id}（company_id 由 JWT 覆写；未识别的额外键会一并透传存储并在读取接口回显）。
 */
@Schema(name = "AftersalesRemindSetBody", description = "售后提醒设置入参（2 键；query/form 与 JSON body 等价合并，body 优先）")
public class AftersalesRemindSetBodyDoc {

	@Schema(
			description =
					"提醒内容（去 HTML 标签后 Unicode 码点数 ≤200，超出报「售后内容最大长度不超过200个汉字」；"
							+ "is_open 归一为 true 时去标签文本必填，否则「售后内容必填」。原样含标签存储，读取时转字符串）",
			example = "亲，退货前请先联系客服确认地址哦")
	public String intro;

	@Schema(
			description =
					"是否开启（可选；布尔或字符串 true/false（忽略大小写），归一为字符串 \"true\"/\"false\" 存储；"
							+ "null/其他值报「是否开启参数不正确」。读取接口按存储值 ==\"true\" 输出布尔）",
			example = "true")
	public Object is_open;
}