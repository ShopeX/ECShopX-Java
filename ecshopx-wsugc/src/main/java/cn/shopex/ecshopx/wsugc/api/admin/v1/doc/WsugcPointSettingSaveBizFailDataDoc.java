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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存积分设置失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WsugcPointSettingSaveBizFailData")
public class WsugcPointSettingSaveBizFailDataDoc {

	@Schema(description = "错误文案：setting 不能为空（null/空白串/空对象/解析空）/ setting 不是合法的 JSON（字符串解析失败）/ setting 须为 JSON 对象（其他类型/值序列化失败）/ contentCheck_url 仅允许 https://api.weixin.qq.com（SSRF 守卫）/ 未查询到更新数据（更新 0 行）", example = "setting 不能为空")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
