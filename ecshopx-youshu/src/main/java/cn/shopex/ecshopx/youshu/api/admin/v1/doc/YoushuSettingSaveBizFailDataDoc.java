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


package cn.shopex.ecshopx.youshu.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；腾讯有数参数设置业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 * 两种文案：未查询到更新数据（id 非 blank 且本租户无行）；有数 API 地址仅允许 https://zhls.qq.com 或 https://test.zhls.qq.com（api_url/sandbox_api_url 守卫拒绝）。
 */
@Schema(name = "YoushuSettingSaveBizFailData")
public class YoushuSettingSaveBizFailDataDoc {

	@Schema(description = "错误文案（两种固定）", example = "有数 API 地址仅允许 https://zhls.qq.com 或 https://test.zhls.qq.com")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
