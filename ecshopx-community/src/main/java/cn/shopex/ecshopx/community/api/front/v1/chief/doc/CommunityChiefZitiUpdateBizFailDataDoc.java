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
 * 仅 OpenAPI 文档；修改自提点失败 data（message + status_code 422）：无效的自提点（path 非正整数/无行）/ 未查询到更新数据（UPDATE 0 行或重查 null）/ 参数类型错误（regions 序列化失败）。
 */
@Schema(name = "CommunityChiefZitiUpdateBizFailData")
public class CommunityChiefZitiUpdateBizFailDataDoc {

	@Schema(description = "错误文案（三种固定）", example = "无效的自提点")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
