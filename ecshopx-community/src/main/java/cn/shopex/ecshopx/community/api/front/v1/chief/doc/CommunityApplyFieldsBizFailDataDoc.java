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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请字段失败 data（ResourceException → 嵌入 422）：配置字段数据解析失败（handleData/缓存序列化 JSON 异常）/ 操作失败！缓存时间必须大于0秒（TTL 配置≤0，理论形态）。
 */
@Schema(name = "CommunityApplyFieldsBizFailData")
public class CommunityApplyFieldsBizFailDataDoc {

	@Schema(description = "错误文案（两种固定）", example = "配置字段数据解析失败")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
